// order-service/src/main/java/com/groupeisi/orderservice/entity/Commande.java
package com.groupeisi.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "commande")
@Data
@ToString(exclude = {"transactionPayment", "livraison"}) // Évite les boucles de référence dans les logs
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    private UUID acheteurId;

    @NotNull
    private UUID producteurId;

    @NotNull
    private BigDecimal montantTotal;

    @NotNull
    private UUID lotId;

    @NotNull
    private BigDecimal quantite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CommandeStatus statut = CommandeStatus.CREEE;

    // Relations One-to-One
    @OneToOne(mappedBy = "commande", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TransactionPayment transactionPayment;

    @OneToOne(mappedBy = "commande", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Livraison livraison;

    private ZonedDateTime dateCreation = ZonedDateTime.now();
}

