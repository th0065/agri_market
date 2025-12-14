package com.groupeisi.authservice.repository;

import com.groupeisi.authservice.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {

    // Pour la synchronisation: trouver l'utilisateur par l'ID Keycloak (Subject du JWT)
    Optional<Utilisateur> findByKeycloakId(String keycloakId);

}