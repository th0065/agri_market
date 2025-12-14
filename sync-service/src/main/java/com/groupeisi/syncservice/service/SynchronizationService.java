// src/main/java/com/groupeisi/syncservice/service/SynchronizationService.java
package com.groupeisi.syncservice.service;

import com.groupeisi.syncservice.entity.DocumentMetadata;
import com.groupeisi.syncservice.repository.DocumentMetadataRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.time.ZonedDateTime;

@Service
public class SynchronizationService {

    private final DocumentMetadataRepository metadataRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${traceability.exchange}")
    private String traceabilityExchange;

    @Value("${traceability.routing-key}")
    private String traceabilityRoutingKey;

    public SynchronizationService(DocumentMetadataRepository metadataRepository, RabbitTemplate rabbitTemplate) {
        this.metadataRepository = metadataRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Gère un changement détecté par le Change Feed.
     */
    @Transactional
    public void handleCouchDBChange(String docId, String rev, String seq, JsonNode doc) {

        // Ignorer les documents de design ou de configuration de CouchDB
        if (docId.startsWith("_design/")) {
            return;
        }

        // 1. Persistance/Mise à jour des métadonnées dans PostgreSQL
        DocumentMetadata metadata = metadataRepository.findByCouchDbDocId(docId)
                .orElseGet(DocumentMetadata::new);

        metadata.setCouchDbDocId(docId);
        metadata.setCouchDbRev(rev);
        metadata.setLastSeq(seq);
        metadata.setDateProcessed(ZonedDateTime.now());

        // CORRECTION 1: Gérer le cas où le champ "type" est manquant ou null
        String docType = (doc.has("type") && doc.get("type") != null) ? doc.get("type").asText() : "lot";
        metadata.setDocumentType(docType);

        metadataRepository.save(metadata);

        // 2. Traitement des données métier et publication de l'événement

        // CORRECTION 2: Vérifier explicitement si les nœuds "lotId" et "description" existent avant d'appeler asText()
        JsonNode lotIdNode = doc.get("lotId");
        JsonNode descriptionNode = doc.get("description");

        String lotId = lotIdNode != null && !lotIdNode.isNull() ? lotIdNode.asText() : "UNKNOWN_LOT_ID";
        String description = descriptionNode != null && !descriptionNode.isNull() ? descriptionNode.asText() : "No description provided";
        String type = metadata.getDocumentType();

        // 3. Publication de l'événement de traçabilité
        String eventMessage = String.format(
                "{\"source\": \"sync-service\", \"documentId\": \"%s\", \"eventType\": \"DATA_SYNCHRONIZED\", \"dataType\": \"%s\", \"payload\": %s}",
                docId,
                type.toUpperCase(),
                doc.toString()
        );

        rabbitTemplate.convertAndSend(traceabilityExchange, traceabilityRoutingKey, eventMessage);

        System.out.println("Synchronisation et événement traçabilité publié pour DocID: " + docId + ", Type: " + type);
    }
}