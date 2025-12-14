package com.groupeisi.orderservice.controller;

import com.groupeisi.orderservice.entity.Commande;
import com.groupeisi.orderservice.entity.TransactionPayment;
import com.groupeisi.orderservice.service.LogisticsService;
import com.groupeisi.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

// DTO pour la création de commande (Acheteur)
record CreateOrderRequest(UUID lotId, BigDecimal quantite, BigDecimal montantTotal, UUID producteurId) {}

// DTO pour la confirmation de livraison (Transporteur)
record DeliveryConfirmationRequest(Double latitude, Double longitude, String signatureUrl, String photoUrl) {}

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    @Autowired private OrderService orderService;
    @Autowired private LogisticsService logisticsService;

    /**
     * POST /api/v1/orders : Création de la commande.
     * Rôle : ACHETEUR
     */
    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('ROLE_ACHETEUR')")
    public ResponseEntity<Commande> createOrder(@AuthenticationPrincipal Jwt jwt,
                                                @RequestBody CreateOrderRequest request) {

        Commande newCommande = new Commande();
        newCommande.setAcheteurId(UUID.fromString(jwt.getSubject()));
        newCommande.setLotId(request.lotId());
        newCommande.setQuantite(request.quantite());
        newCommande.setMontantTotal(request.montantTotal());
        newCommande.setProducteurId(request.producteurId());

        Commande commande = orderService.createOrder(newCommande);
        return new ResponseEntity<>(commande, HttpStatus.CREATED);
    }

    /**
     * POST /api/v1/orders/{id}/pay : Initiation du paiement séquestré (Mobile Money Push).
     * Rôle : ACHETEUR
     */
    @PostMapping("/orders/{id}/pay")
    @PreAuthorize("hasAuthority('ROLE_ACHETEUR')")
    public ResponseEntity<TransactionPayment> initiatePayment(@PathVariable UUID id,
                                                              @RequestParam String acheteurPhone) {

        Commande commande = orderService.getCommandeById(id);
        TransactionPayment tx = orderService.initiateEscrowTransaction(commande, acheteurPhone);

        return ResponseEntity.accepted().body(tx);
    }

    /**
     * POST /mm-callback/confirmation/{referenceMM} : Endpoint pour les callbacks/webhooks Mobile Money.
     * Rôle : PUBLIC (sécurisé par IP/Clé API du MM)
     */
    @PostMapping("/mm-callback/confirmation/{referenceMM}")
    public ResponseEntity<Commande> handleMmConfirmation(@PathVariable String referenceMM) {
        try {
            // Orchestration : Vérification MM, Dépôt Escrow, Lancement Logistique
            Commande commande = orderService.handleMmConfirmationAndEscrow(referenceMM);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * POST /api/v1/deliveries/{id}/confirm : Confirmation de livraison par le Transporteur.
     * Rôle : TRANSPORTEUR
     */
    @PostMapping("/deliveries/{id}/confirm")
    @PreAuthorize("hasAuthority('ROLE_TRANSPORTEUR')")
    public ResponseEntity<Commande> confirmDelivery(@PathVariable UUID id, // ID de la LIVRAISON
                                                    @RequestBody DeliveryConfirmationRequest request) {
        try {
            // 1. Enregistrement des preuves et mise à jour du statut à LIVREE
            Commande commande = logisticsService.confirmDelivery(
                    id,
                    request.latitude(),
                    request.longitude(),
                    request.signatureUrl(),
                    request.photoUrl()
            );

            // 2. Libération de l'Escrow et transfert des fonds
            // Le numéro de téléphone du producteur est un paramètre à récupérer
            String producteurPhone = "221771234567"; // A remplacer par un appel auth-service
            Commande finalCommande = orderService.finalizeDeliveryAndReleaseEscrow(commande.getId(), producteurPhone);

            return ResponseEntity.ok(finalCommande);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors de la finalisation de la commande: " + e.getMessage());
        }
    }
}