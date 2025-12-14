package com.groupeisi.notificationservice.service;


import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class NotificationListener {

    @Autowired
    private NotificationService notificationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Écoute les événements de l'Order Service.
     */
    @RabbitListener(queues = "${queues.order-events}")
    public void handleOrderEvents(String message) {
        try {
            JsonNode payload = objectMapper.readTree(message);

            // On suppose que l'événement JSON contient un champ "type" (ex: PAIEMENT_ESCROWED)
            if (payload.has("eventType")) {
                String eventType = payload.get("eventType").asText();
                notificationService.processOrderEvent(eventType, payload);
            } else {
                System.err.println("Événement de commande sans 'eventType' : " + message);
            }

        } catch (Exception e) {
            System.err.println("Erreur de traitement d'événement de commande: " + e.getMessage());
        }
    }

    /**
     * Écoute les événements du Traceability Service (après ancrage blockchain réussi).
     */
    @RabbitListener(queues = "${queues.traceability-events}")
    public void handleTraceabilityEvents(String message) {
        try {
            JsonNode payload = objectMapper.readTree(message);

            if (payload.has("eventType")) {
                String eventType = payload.get("eventType").asText();
                notificationService.processTraceabilityEvent(eventType, payload);
            }

        } catch (Exception e) {
            System.err.println("Erreur de traitement d'événement de traçabilité: " + e.getMessage());
        }
    }
}