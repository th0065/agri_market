package com.groupeisi.authservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "transporteur")
@Data
@EqualsAndHashCode(callSuper = true) // Nécessaire avec Lombok pour l'héritage
public class Transporteur extends Utilisateur {

    // L'ID est hérité de Utilisateur

    @Size(max = 50)
    @Column(name = "type_vehicule", nullable = false)
    private String typeVehicule; // Ex: Camionnette, Camion frigorifique, Tricycle

    @Size(max = 100)
    @Column(name = "numero_licence", unique = true, nullable = false)
    private String numeroLicence;

    // Pour définir les zones géographiques où le transporteur peut opérer
    @Column(name = "zone_disponibilite")
    private String zoneDisponibilite; // Peut être une liste JSON ou une chaîne de caractères descriptives
}