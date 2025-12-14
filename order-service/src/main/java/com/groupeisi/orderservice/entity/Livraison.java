package com.groupeisi.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "livraison")
@Data
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "commande_id", referencedColumnName = "id")
    private Commande commande;

    @NotNull
    private UUID transporteurId;

    @NotNull
    @Column(name = "adresse_destination", columnDefinition = "TEXT")
    private String adresseDestination;

    private Double latitudeLivraison;

    private Double longitudeLivraison;

    private String statutLivraison; // ASSIGNE, EN_ROUTE, ARRIVEE, CONFIRMEE

    // Preuves de confirmation
    @Column(name = "signature_numerique_url")
    private String signatureNumeriqueUrl;

    @Column(name = "photo_confirmation_url")
    private String photoConfirmationUrl;

    private ZonedDateTime dateLivraisonConfirmee;
}