package com.groupeisi.notificationservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "notification_log")
@Data
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "recipient_id")
    private UUID recipientId; // L'utilisateur cible (Producteur, Acheteur, Transporteur)

    @NotNull
    @Column(name = "recipient_type")
    private String recipientType; // EMAIL, SMS, PUSH

    @NotNull
    @Column(name = "event_source")
    private String eventSource; // ORDER_SERVICE, TRACEABILITY_SERVICE

    @NotNull
    @Column(name = "event_type")
    private String eventType; // PAIEMENT_ESCROWED, ANCHOR_SUCCESS

    @Column(name = "subject_or_type")
    private String subjectOrType; // Sujet de l'email ou type de SMS

    @Column(name = "content", columnDefinition = "TEXT")
    private String content; // Corps du message envoyé

    @NotNull
    @Column(name = "status")
    private String status; // SENT, FAILED, PENDING

    private ZonedDateTime dateSent = ZonedDateTime.now();
}