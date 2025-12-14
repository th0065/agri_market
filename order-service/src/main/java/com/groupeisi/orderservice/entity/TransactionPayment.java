package com.groupeisi.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "transaction_payment")
@Data
public class TransactionPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @NotNull
    private BigDecimal montant;

    @Column(name = "reference_mm")
    private String referenceMM;

    @Column(name = "tx_hash_escrow")
    private String txHashEscrow;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus statut;
}

