package com.groupeisi.orderservice.service;

import com.groupeisi.orderservice.entity.Commande;
import com.groupeisi.orderservice.entity.CommandeStatus;
import com.groupeisi.orderservice.entity.PaymentStatus;
import com.groupeisi.orderservice.entity.TransactionPayment;
import com.groupeisi.orderservice.repository.CommandeRepository;
import com.groupeisi.orderservice.repository.TransactionPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired private CommandeRepository commandeRepository;
    @Autowired private TransactionPaymentRepository paymentRepository;
    @Autowired private WebClient productServiceWebClient;
    @Autowired private MobileMoneyService mmService;
    @Autowired private EscrowService escrowService;
    @Autowired private LogisticsService logisticsService;

    public Commande getCommandeById(UUID id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande non trouvée."));
    }

    // 1. CRÉATION DE COMMANDE
    @Transactional
    public Commande createOrder(Commande newCommande) {
        // ÉTAPE 1 : Appel synchrone au product-service pour RÉSERVER le stock
        try {
            productServiceWebClient.put()
                    .uri("/lots/" + newCommande.getLotId() + "/reserve")
                    .bodyValue(newCommande.getQuantite())
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock insuffisant ou lot non disponible.");
        }

        // ÉTAPE 2 : Sauvegarde
        newCommande.setStatut(CommandeStatus.EN_ATTENTE_PAIEMENT);
        return commandeRepository.save(newCommande);
    }

    // 2. INITIATION PAIEMENT
    @Transactional
    public TransactionPayment initiateEscrowTransaction(Commande commande, String acheteurPhone) {
        if (commande.getStatut() != CommandeStatus.EN_ATTENTE_PAIEMENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La commande n'est pas en attente de paiement.");
        }

        // 1. Initialisation Mobile Money (déclenche le push de paiement)
        String mmRef = mmService.initiatePayment(commande.getMontantTotal(), acheteurPhone);

        // 2. Enregistrement initial de la Transaction
        TransactionPayment tx = new TransactionPayment();
        tx.setCommande(commande);
        tx.setMontant(commande.getMontantTotal());
        tx.setReferenceMM(mmRef);
        tx.setStatut(PaymentStatus.PENDING_MM);

        return paymentRepository.save(tx);
    }

    // 3. CALLBACK MM & DÉPÔT ESCROW
    @Transactional
    public Commande handleMmConfirmationAndEscrow(String referenceMM) throws Exception {
        TransactionPayment tx = paymentRepository.findByReferenceMM(referenceMM)
                .orElseThrow(() -> new RuntimeException("Transaction MM non trouvée."));

        // Validation finale du paiement
        if (!mmService.checkPaymentStatus(referenceMM)) {
            tx.setStatut(PaymentStatus.ANNULE);
            tx.getCommande().setStatut(CommandeStatus.ANNULEE);
            paymentRepository.save(tx);
            throw new RuntimeException("Paiement Mobile Money échoué.");
        }

        // ÉTAPE 1 : Dépôt sur la Blockchain (ESCROW)
        String txHash = escrowService.depositFunds(tx.getCommande().getId(), tx.getMontant());
        tx.setTxHashEscrow(txHash);
        tx.setStatut(PaymentStatus.ESCROWED);
        paymentRepository.save(tx);

        // ÉTAPE 2 : Lancement de la Logistique
        Commande commande = tx.getCommande();
        commande.setStatut(CommandeStatus.PAIEMENT_ESCROWED);
        commandeRepository.save(commande);

        // Assignation du transporteur (déclenche EN_PREPARATION)
        // L'adresse de destination serait récupérée via un appel auth-service
        logisticsService.assignTransporter(commande, "Adresse acheteur simulée");

        return commande;
    }

    // 4. LIBÉRATION ESCROW APRÈS LIVRAISON
    @Transactional
    public Commande finalizeDeliveryAndReleaseEscrow(UUID commandeId, String producteurPhone) throws Exception {
        Commande commande = getCommandeById(commandeId);

        if (commande.getStatut() != CommandeStatus.LIVREE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La livraison n'est pas confirmée (statut: LIVREE).");
        }

        TransactionPayment tx = paymentRepository.findByCommandeId(commande.getId())
                .orElseThrow(() -> new RuntimeException("Transaction de paiement non trouvée."));

        // ÉTAPE 1 : Libération Blockchain
        String releaseTxHash = escrowService.releaseFunds(commande.getId());

        // ÉTAPE 2 : Transfert final Mobile Money
        mmService.transferFunds(tx.getMontant(), producteurPhone);

        // ÉTAPE 3 : Mise à jour des statuts
        tx.setTxHashEscrow(releaseTxHash);
        tx.setStatut(PaymentStatus.LIBERE);
        paymentRepository.save(tx);

        commande.setStatut(CommandeStatus.FONDS_LIBERES);

        return commandeRepository.save(commande);
    }
}