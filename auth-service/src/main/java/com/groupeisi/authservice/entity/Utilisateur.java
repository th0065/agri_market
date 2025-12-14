package com.groupeisi.authservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED) // Permet à Producteur d'hériter
@Data // Lombok: Getters, Setters, toString, equals, hashCode
public class Utilisateur {

    @Id
    private UUID id; // Utilisation de UUID pour la cohérence distribuée

    @Column(name = "keycloak_id", unique = true, nullable = false)
    private String keycloakId; // L'ID réel fourni par Keycloak

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(unique = true, nullable = false)
    private String telephone;

    private String adresse;

    @Column(nullable = false)
    private String role; // Ex: PRODUCTEUR, ACHETEUR, TRANSPORTEUR, ADMIN

    @Column(name = "date_creation")
    private ZonedDateTime dateCreation = ZonedDateTime.now();

    @Column(name = "est_verifie")
    private boolean estVerifie = false;

    // Constructeur, etc. (gérés par @Data de Lombok)
}