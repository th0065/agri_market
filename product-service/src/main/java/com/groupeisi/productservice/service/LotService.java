package com.groupeisi.productservice.service;

import com.groupeisi.productservice.entity.Lot;
import com.groupeisi.productservice.entity.LotStatus;
import com.groupeisi.productservice.repository.LotRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class LotService {

    private final LotRepository lotRepository;
    private final RabbitTemplate rabbitTemplate; // Pour envoyer des messages (communication asynchrone)

    @Value("${traceability.exchange}")
    private String traceabilityExchange;

    @Value("${traceability.routing-key}")
    private String lotCreatedRoutingKey;

    @Autowired
    public LotService(LotRepository lotRepository, RabbitTemplate rabbitTemplate, MinioService minioService) {
        this.lotRepository = lotRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.minioService = minioService;
    }
    private final MinioService minioService;

    /**
     * Crée un nouveau Lot et publie un événement pour la traçabilité.
     * (F2 Producteur)
     */
    @Transactional
    public Lot createAndPublishLot(Lot lot) {
        lot.setStatut(LotStatus.DISPONIBLE);
        Lot savedLot = lotRepository.save(lot);

        // 1. Déclenche un événement pour le Service Traçabilité
        String eventMessage = String.format(
                "{\"lotId\": \"%s\", \"producteurId\": \"%s\", \"description\": \"Lot initial déclaré: %s\"}",
                savedLot.getId(),
                savedLot.getProducteurId(),
                savedLot.getProduct().getNom()
        );

        // 2. Envoi du message à RabbitMQ
        rabbitTemplate.convertAndSend(traceabilityExchange, lotCreatedRoutingKey, eventMessage);

        return savedLot;
    }

    /**
     * Retourne le catalogue des produits disponibles pour les Acheteurs.
     * (F1 Acheteur)
     */
    public List<Lot> getAvailableCatalogue() {
        return lotRepository.findByStatut(LotStatus.DISPONIBLE);
    }
    public List<Lot> findLotsByProducteurId(UUID producteurId) {
        return lotRepository.findByProducteurId(producteurId);
    }

    /**
     * Mise à jour du statut par un autre service (ex: Service Commandes après une vente)
     */
    public Lot updateLotStatus(UUID lotId, LotStatus newStatus) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new RuntimeException("Lot non trouvé."));

        // Logique de validation de la transition de statut...
        lot.setStatut(newStatus);

        // On pourrait aussi publier un événement de mise à jour ici si nécessaire
        return lotRepository.save(lot);
    }

    /**
     * Crée un nouveau Lot, gère l'upload de photo, et publie l'événement lot.ready.
     * (F2 Producteur)
     */
    @Transactional
    public Lot createAndPublishLot(Lot lot, MultipartFile photoFile) throws IOException {
        // Le lot est d'abord enregistré pour obtenir son ID
        lot.setStatut(LotStatus.DISPONIBLE);
        Lot savedLot = lotRepository.save(lot);

        // 1. Upload de la photo vers MinIO
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoUrl = minioService.uploadFile(photoFile, savedLot.getId());
            savedLot.setPhotoUrl(photoUrl);
            lotRepository.save(savedLot); // Mise à jour de l'URL dans la DB
        }

        // 2. Déclenche l'événement pour la traçabilité (vers sync-service ou traceability-service)
        String eventMessage = String.format(
                "{\"lotId\": \"%s\", \"producteurId\": \"%s\", \"dateCreation\": \"%s\", \"action\": \"Lot créé et prêt\"}",
                savedLot.getId(),
                savedLot.getProducteurId(),
                savedLot.getDateDeclaration()
        );

        // Envoi du message avec la nouvelle routing-key 'lot.ready'
        rabbitTemplate.convertAndSend(traceabilityExchange, "lot.ready", eventMessage);

        return savedLot;
}
}