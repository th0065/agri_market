package com.groupeisi.orderservice.entity;

public enum CommandeStatus {
    CREEE,
    EN_ATTENTE_PAIEMENT,
    PAIEMENT_ESCROWED,
    EN_PREPARATION, // Le producteur prépare
    EN_TRANSIT,     // Le transporteur est en route
    LIVREE,         // Livraison confirmée (preuves)
    FONDS_LIBERES,  // Transaction finale terminée
    ANNULEE
}
