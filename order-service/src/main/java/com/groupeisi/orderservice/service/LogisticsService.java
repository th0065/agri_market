// order-service/src/main/java/com/groupeisi/orderservice/service/LogisticsService.java
package com.groupeisi.orderservice.service;

import com.groupeisi.orderservice.entity.Commande;
import com.groupeisi.orderservice.entity.CommandeStatus;
import com.groupeisi.orderservice.entity.Livraison;
import com.groupeisi.orderservice.repository.CommandeRepository;
import com.groupeisi.orderservice.repository.LivraisonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.time.ZonedDateTime;

@Service
public class LogisticsService {

    @Autowired private LivraisonRepository livraisonRepository;
    @Autowired private CommandeRepository commandeRepository;

    private UUID findBestTransporter(Commande commande) {
        // SIMULATION : Logique d'assignation automatique du transporteur le plus proche/disponible
        System.out.println("LOGISTIQUE : Assignation automatique du transporteur...");
        return UUID.randomUUID(); // ID Transporteur simulé
    }

    /**
     * Crée et assigne un transporteur après que l'Escrow est confirmé.
     */
    @Transactional
    public Livraison assignTransporter(Commande commande, String adresseDestination) {
        UUID transporterId = findBestTransporter(commande);

        Livraison livraison = new Livraison();
        livraison.setCommande(commande);
        livraison.setTransporteurId(transporterId);
        livraison.setAdresseDestination(adresseDestination);
        livraison.setStatutLivraison("ASSIGNE");

        commande.setStatut(CommandeStatus.EN_PREPARATION);
        commandeRepository.save(commande);

        return livraisonRepository.save(livraison);
    }

    public Livraison findDelivery(UUID livraisonId) {
        return livraisonRepository.findById(livraisonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livraison non trouvée."));
    }

    /**
     * Enregistre les preuves de livraison (Photo + GPS + Signature) et met à jour le statut.
     */
    @Transactional
    public Commande confirmDelivery(UUID livraisonId, Double lat, Double lon, String signatureUrl, String photoUrl) {
        Livraison livraison = findDelivery(livraisonId);

        livraison.setSignatureNumeriqueUrl(signatureUrl);
        livraison.setPhotoConfirmationUrl(photoUrl);
        livraison.setLatitudeLivraison(lat);
        livraison.setLongitudeLivraison(lon);
        livraison.setStatutLivraison("CONFIRMEE");
        livraison.setDateLivraisonConfirmee(ZonedDateTime.now());

        livraisonRepository.save(livraison);

        // Mise à jour de la commande au statut LIVREE
        Commande commande = livraison.getCommande();
        commande.setStatut(CommandeStatus.LIVREE);
        commandeRepository.save(commande);

        return commande;
    }
}