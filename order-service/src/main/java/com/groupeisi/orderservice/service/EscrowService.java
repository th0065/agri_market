package com.groupeisi.orderservice.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class EscrowService {

    // Ce service nécessiterait l'intégration de Web3j (comme dans traceability-service)

    /**
     * Déclenche la fonction 'deposit' sur le Smart Contract Escrow (Séquestre).
     */
    public String depositFunds(UUID commandeId, BigDecimal amount) {
        System.out.printf("[SC ESCROW] Dépôt initié pour Commande %s (Montant: %s).\n",
                commandeId, amount);
        // SIMULATION de HASH de transaction Blockchain
        return "ESCROW_TX_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Déclenche la fonction 'release' sur le Smart Contract Escrow (Libération).
     */
    public String releaseFunds(UUID commandeId) {
        System.out.printf("[SC ESCROW] Libération des fonds initiée pour Commande %s.\n",
                commandeId);
        // SIMULATION de HASH de transaction Blockchain
        return "ESCROW_RELEASE_TX_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}