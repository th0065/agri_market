package com.groupeisi.authservice.service;

import com.groupeisi.authservice.entity.Producteur;
import com.groupeisi.authservice.entity.Utilisateur;
import com.groupeisi.authservice.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    /**
     * Recherche un utilisateur par son ID Keycloak (Subject du JWT).
     */
    public Utilisateur findByKeycloakId(String keycloakId) {
        return utilisateurRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé dans la base de données métier"));
    }

    /**
     * Crée ou met à jour le profil métier d'un utilisateur.
     * Cette méthode est appelée après la première connexion Keycloak pour
     * créer l'enregistrement dans la base de données métier PostgreSQL.
     */
    public Utilisateur saveOrUpdateProfile(Utilisateur user, String keycloakId) {

        // Tentative de récupération pour mise à jour
        Utilisateur existingUser = utilisateurRepository.findByKeycloakId(keycloakId).orElse(null);

        if (existingUser != null) {
            // Mise à jour : conserve l'ID JPA existant
            user.setId(existingUser.getId());
            user.setDateCreation(existingUser.getDateCreation()); // Ne pas modifier la date de création
        } else {
            // Nouvelle création : Utilise l'ID Keycloak comme ID JPA pour la cohérence
            user.setId(UUID.fromString(keycloakId));
            user.setKeycloakId(keycloakId);
        }

        // Logique de validation métier (ex: vérification du rôle avant de créer un Producteur)
        if ("PRODUCTEUR".equalsIgnoreCase(user.getRole()) && !(user instanceof Producteur)) {
            // Pour l'instant, on suppose que le contrôleur gère le bon type
            // Logique plus complexe nécessaire ici si l'on gère les DTOs
        }

        return utilisateurRepository.save(user);
    }

    /**
     * Fonctionnalité F1 ADMIN : Valide manuellement un nouvel utilisateur.
     */
    public Utilisateur validateUser(UUID userId) {
        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));

        user.setEstVerifie(true);
        return utilisateurRepository.save(user);
    }
    public Optional<Utilisateur> findById(UUID id) {
        return utilisateurRepository.findById(id);
    }
}