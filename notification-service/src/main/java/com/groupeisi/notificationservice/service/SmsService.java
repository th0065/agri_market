package com.groupeisi.notificationservice.service;

import org.springframework.stereotype.Service;

@Service
public class SmsService {

    // NOTE : En production, ce service utiliserait une librairie SDK (Twilio, Orange API, etc.)

    public void sendSms(String phoneNumber, String message) {
        try {
            // SIMULATION d'appel à l'API SMS
            // Ex: TwilioRestClient.sendMessage(from, to, body);

            if (phoneNumber.startsWith("221")) { // Validation simple du format sénégalais
                Thread.sleep(500); // Simule le temps de latence de l'API externe
                System.out.printf("[SMS] SMS envoyé à %s - Message: %s\n", phoneNumber, message);
            } else {
                throw new IllegalArgumentException("Numéro de téléphone non valide.");
            }

        } catch (Exception e) {
            System.err.printf("[SMS] Échec d'envoi à %s. Erreur: %s\n", phoneNumber, e.getMessage());
            throw new RuntimeException("Échec de l'envoi de SMS: " + e.getMessage());
        }
    }
}