// src/main/java/com/senegaltech/authservice/model/Producteur.java
package com.groupeisi.authservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Entity
@Table(name = "producteur")
@Data
public class Producteur extends Utilisateur {

    // L'ID est hérité de Utilisateur

    @Size(max = 50)
    @Column(name = "code_producteur", unique = true, nullable = false)
    private String codeProducteur;

    @Size(max = 50)
    @Column(name = "statut_agricole")
    private String statutAgricole;

    // Pour la localisation (exemple de format JSONB ou String pour les coordonnées GPS)
    @Column(name = "zone_production")
    private String zoneProduction; // Format: "latitude,longitude"
}