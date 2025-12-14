package com.groupeisi.notificationservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    private static final String FROM_EMAIL = "no-reply@agri-senegal.com";

    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(FROM_EMAIL);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            System.out.printf("[EMAIL] E-mail envoyé à %s - Sujet: %s\n", to, subject);

        } catch (Exception e) {
            System.err.printf("[EMAIL] Échec d'envoi à %s. Erreur: %s\n", to, e.getMessage());
            throw new RuntimeException("Échec de l'envoi d'e-mail: " + e.getMessage());
        }
    }
}