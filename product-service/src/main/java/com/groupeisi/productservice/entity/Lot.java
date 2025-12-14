package com.groupeisi.productservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "lot")
@Data
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne // Un Lot référence un seul Produit (référence)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull
    @Min(value = 0)
    private BigDecimal quantiteStock; // Quantité restante disponible

    @Column(name = "quantite_initiale", nullable = false)
    private BigDecimal quantiteInitiale;

    @NotNull
    @Column(name = "producteur_id", nullable = false)
    private UUID producteurId; // ID Keycloak/UUID du Producteur (lien vers auth-service)

    @Column(name = "prix_unitaire", nullable = false)
    private BigDecimal prixUnitaire; // Prix pour une unité de mesure (ex: 500 XOF/KG)

    // Statut du Lot : DISPONIBLE, VENDU, EN_PREPARATION, ARCHIVE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LotStatus statut = LotStatus.DISPONIBLE;

    @Column(name = "date_declaration", nullable = false)
    private ZonedDateTime dateDeclaration = ZonedDateTime.now();

    @Column(name = "date_recolte")
    private ZonedDateTime dateRecolte;

    @Column(name = "date_conditionnement")
    private ZonedDateTime dateConditionnement;

    @Column(name = "photo_url", columnDefinition = "TEXT")
    private String photoUrl; // URL de la photo dans MinIO

    // Ajoutez un champ pour stocker les métadonnées de CouchDB pour la synchronisation
    @Column(name = "couchdb_doc_id", unique = true)
    private String couchDbDocId;
    // Champ qui sera utilisé pour le synchronisation CouchDB si mode hors-ligne activé
    // private String couchdbReplicationId;

}

