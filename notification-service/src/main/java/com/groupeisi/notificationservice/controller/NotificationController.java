package com.groupeisi.notificationservice.controller;

import com.groupeisi.notificationservice.service.EmailService;
import com.groupeisi.notificationservice.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// DTO de test simple
record SendTestRequest(String recipient, String subject, String content, String type) {}

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @Autowired private EmailService emailService;
    @Autowired private SmsService smsService;

    /**
     * POST /api/v1/notifications/send : Envoi manuel (pour test ou alerte admin).
     * Rôle : ADMIN (uniquement)
     */
    @PostMapping("/send")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> sendTestNotification(@RequestBody SendTestRequest request) {
        try {
            if ("EMAIL".equalsIgnoreCase(request.type())) {
                emailService.sendEmail(request.recipient(), request.subject(), request.content());
                return ResponseEntity.ok("E-mail de test envoyé à " + request.recipient());
            } else if ("SMS".equalsIgnoreCase(request.type())) {
                smsService.sendSms(request.recipient(), request.content());
                return ResponseEntity.ok("SMS de test envoyé à " + request.recipient());
            } else {
                return ResponseEntity.badRequest().body("Type de notification non supporté.");
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Échec de l'envoi : " + e.getMessage());
        }
    }
}