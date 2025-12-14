package com.groupeisi.productservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Entity
@Table(name = "product")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String nom; // Ex: Mangue, Mil, Arachide

    private String description;

    @NotBlank
    @Column(name = "unite_mesure", nullable = false)
    private String uniteMesure; // Ex: KG, Sac, Unité

    @ManyToOne(fetch = FetchType.LAZY) // Un Produit appartient à une Catégorie
    @JoinColumn(name = "category_id")
    private Category category;

    // Référence au Producteur initial ou à l'Admin qui a créé la référence (facultatif)
    // private UUID createdByUserId; 
}