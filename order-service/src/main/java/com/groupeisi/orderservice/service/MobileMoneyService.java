// order-service/src/main/java/com/groupeisi/orderservice/service/MobileMoneyService.java
package com.groupeisi.orderservice.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class MobileMoneyService {

    // SIMULATION : Déclenche le push de paiement (Orange Money, Wave, etc.)
    public String initiatePayment(BigDecimal amount, String phoneNumber) {
        System.out.printf("[MM API] PUSH INITIÉ : %s vers %s. Référence: %s\n",
                amount, phoneNumber, "MM_REF_" + UUID.randomUUID().toString());
        return "MM_REF_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // SIMULATION : Vérifie le statut via le SDK/API
    public boolean checkPaymentStatus(String referenceMM) {
        // En prod: appel à l'API de vérification de l'opérateur
        return Math.random() < 0.95;
    }

    // SIMULATION : Transfert final au producteur
    public void transferFunds(BigDecimal amount, String producteurPhoneNumber) {
        System.out.printf("[MM API] TRANSFERT FINAL : %s XOF envoyé à %s (Producteur).\n",
                amount, producteurPhoneNumber);
    }
}