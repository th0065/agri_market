package com.groupeisi.authservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "acheteur")
@Data
@EqualsAndHashCode(callSuper = true) // Nécessaire avec Lombok pour l'héritage
public class Acheteur extends Utilisateur {

    // L'ID est hérité de Utilisateur

    @Size(max = 50)
    @Column(name = "code_acheteur", unique = true, nullable = false)
    private String codeAcheteur;

    @Size(max = 50)
    @Column(name = "mode_paiement_prefere")
    private String modePaiementPrefere; // Ex: Virement, Chèque, Mobile Money
}