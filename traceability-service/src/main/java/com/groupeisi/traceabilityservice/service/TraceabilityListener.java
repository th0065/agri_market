package com.groupeisi.traceabilityservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RabbitListener(queues = "${traceability.queue}")
public class TraceabilityListener {

    @Autowired
    private TraceabilityService traceabilityService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Consomme l'événement 'lot.events.queue' (événement du Product-Service).
     * Utilisé pour ancrer le moment où le lot est déclaré "prêt" et traçable.
     */
    @RabbitListener(queues = "${queues.lot-ready}")
    public void handleLotReadyEvent(String message) {
        System.out.println("Événement reçu [LOT_READY] (Queue: ${queues.lot-ready}): " + message);
        try {
            JsonNode payload = objectMapper.readTree(message);

            // Assurez-vous que le message du product-service contient 'lotId' et 'eventType'
            String lotId = payload.has("lotId") ? payload.get("lotId").asText() : "UNKNOWN_LOT";
            String eventType = "LOT_READY";

            traceabilityService.processAndAnchorEvent(lotId, eventType, message);

        } catch (Exception e) {
            System.err.println("Erreur de traitement de LOT_READY. Message: " + message + ". Erreur: " + e.getMessage());
        }
    }

    /**
     * Consomme l'événement 'traceability.sync.queue' (événement du Sync-Service).
     * Utilisé pour ancrer les données critiques synchronisées depuis le mobile (hors-ligne).
     */
    @RabbitListener(queues = "${queues.traceability-event}")
    public void handleTraceabilityEvent(String message) {
        System.out.println("Événement reçu [SYNC_EVENT] (Queue: ${queues.traceability-event}): " + message);
        try {
            JsonNode payload = objectMapper.readTree(message);

            // Le sync-service envoie les champs documentId, dataType et le payload CouchDB
            String documentId = payload.get("documentId").asText();
            String dataType = payload.get("dataType").asText();
            String eventType = "DATA_SYNCHRONIZED_" + dataType;

            traceabilityService.processAndAnchorEvent(documentId, eventType, message);

        } catch (Exception e) {
            System.err.println("Erreur de traitement de SYNC_EVENT. Message: " + message + ". Erreur: " + e.getMessage());
        }
    }
}