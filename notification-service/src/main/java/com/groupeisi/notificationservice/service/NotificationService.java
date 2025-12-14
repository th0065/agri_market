package com.groupeisi.notificationservice.service;

import com.groupeisi.notificationservice.entity.NotificationLog;
import com.groupeisi.notificationservice.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Service
public class NotificationService {

    @Autowired private EmailService emailService;
    @Autowired private SmsService smsService;
    @Autowired private NotificationLogRepository logRepository;

    // NOTE: Dans une vraie application, vous auriez besoin d'un UserService Client pour 
    // récupérer l'e-mail et le téléphone des UUIDs (Producteur, Acheteur, etc.).

    @Transactional
    public void processOrderEvent(String eventType, JsonNode payload) {
        try {
            UUID commandeId = UUID.fromString(payload.get("id").asText());
            String acheteurEmail = "acheteur@simule.com";
            String producteurEmail = "producteur@simule.com";
            String acheteurPhone = "221770000000";

            String subject = null;
            String body = null;
            String recipient = null;

            switch (eventType) {
                case "PAIEMENT_ESCROWED":
                    // Notifier le Producteur que les fonds sont sécurisés
                    subject = "Commande #" + commandeId.toString().substring(0, 8) + " - Paiement Séquestré";
                    body = "Le paiement a été reçu et est maintenant sécurisé (ESCROW). Veuillez préparer la commande pour la logistique.";
                    emailService.sendEmail(producteurEmail, subject, body);
                    recipient = producteurEmail;
                    break;

                case "LIVREE":
                    // Notifier l'Acheteur que la commande est confirmée LIVREE
                    subject = "Commande #" + commandeId.toString().substring(0, 8) + " - Livraison Confirmée";
                    body = "Votre commande est marquée comme LIVRÉE. Les fonds seront transférés au producteur sous peu.";
                    emailService.sendEmail(acheteurEmail, subject, body);
                    smsService.sendSms(acheteurPhone, "Votre commande est livree.");
                    recipient = acheteurEmail;
                    break;

                case "FONDS_LIBERES":
                    // Notifier le Producteur que l'argent est arrivé
                    subject = "Virement Reçu - Commande #" + commandeId.toString().substring(0, 8);
                    body = "Félicitations, les fonds de la commande ont été libérés de l'Escrow et transférés sur votre compte Mobile Money/Banque.";
                    emailService.sendEmail(producteurEmail, subject, body);
                    recipient = producteurEmail;
                    break;

                default:
                    System.out.println("Type d'événement de commande non géré: " + eventType);
                    return;
            }

            // Enregistrement de l'alerte
            logNotification(UUID.fromString(payload.get("acheteurId").asText()), "EMAIL", "ORDER_SERVICE", eventType, subject, body, "SENT");

        } catch (Exception e) {
            System.err.println("Erreur lors du traitement d'événement de commande: " + e.getMessage());
            // Loguer l'échec
        }
    }

    @Transactional
    public void processTraceabilityEvent(String eventType, JsonNode payload) {
        try {
            String sourceId = payload.get("sourceId").asText();
            String txHash = payload.get("txHash").asText();

            // Les acheteurs/producteurs peuvent être intéressés par la preuve d'ancrage
            String interestedPartyEmail = "blockchain_interest@simule.com";
            UUID interestedPartyId = UUID.randomUUID();

            if (eventType.startsWith("ANCHOR_SUCCESS")) {
                String subject = "Ancrage Blockchain Réussi - " + eventType.replace("ANCHOR_SUCCESS_", "");
                String body = String.format("Le document ID %s a été ancré avec succès. Hash de transaction: %s", sourceId, txHash);

                emailService.sendEmail(interestedPartyEmail, subject, body);

                logNotification(interestedPartyId, "EMAIL", "TRACEABILITY_SERVICE", eventType, subject, body, "SENT");
            }

        } catch (Exception e) {
            System.err.println("Erreur lors du traitement d'événement de traçabilité: " + e.getMessage());
        }
    }

    private void logNotification(UUID recipientId, String type, String source, String event, String subject, String content, String status) {
        NotificationLog log = new NotificationLog();
        log.setRecipientId(recipientId);
        log.setRecipientType(type);
        log.setEventSource(source);
        log.setEventType(event);
        log.setSubjectOrType(subject);
        log.setContent(content);
        log.setStatus(status);
        logRepository.save(log);
    }
}