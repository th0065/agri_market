package com.groupeisi.orderservice.entity;

public enum PaymentStatus {
    PENDING_MM,
    ESCROWED,   // Fonds déposés sur le Smart Contract
    LIBERE,     // Fonds transférés au Producteur
    ANNULE
}
