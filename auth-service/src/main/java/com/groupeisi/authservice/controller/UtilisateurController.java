package com.groupeisi.authservice.controller;

import com.groupeisi.authservice.entity.Acheteur;
import com.groupeisi.authservice.entity.Producteur;
import com.groupeisi.authservice.entity.Transporteur;
import com.groupeisi.authservice.entity.Utilisateur;
import com.groupeisi.authservice.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;

    // 1. Récupération du profil de l'utilisateur actuellement connecté
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Utilisateur> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        return ResponseEntity.ok(utilisateurService.findByKeycloakId(keycloakId));
    }

    // 2. Création/Mise à jour du profil métier (pour Producteur)
    @PostMapping("/producteur-register")
    @PreAuthorize("hasAuthority('ROLE_PRODUCTEUR')")
    public ResponseEntity<Utilisateur> registerProducteurProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody Producteur producteurDetails) {
        producteurDetails.setRole("PRODUCTEUR");
        Utilisateur savedUser = utilisateurService.saveOrUpdateProfile(producteurDetails, jwt.getSubject());
        return ResponseEntity.ok(savedUser);
    }

    // Ajout: Enregistrement Transporteur
    @PostMapping("/transporteur-register")
    @PreAuthorize("hasAuthority('ROLE_TRANSPORTEUR')")
    public ResponseEntity<Utilisateur> registerTransporteurProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody Transporteur transporteurDetails) {
        // Assurez-vous d'avoir une entité Transporteur et les méthodes correspondantes dans le service
        transporteurDetails.setRole("TRANSPORTEUR");
        Utilisateur savedUser = utilisateurService.saveOrUpdateProfile(transporteurDetails, jwt.getSubject());
        return ResponseEntity.ok(savedUser);
    }

    // Ajout: Enregistrement Acheteur
    @PostMapping("/acheteur-register")
    @PreAuthorize("hasAuthority('ROLE_ACHETEUR')")
    public ResponseEntity<Utilisateur> registerAcheteurProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody Acheteur acheteurDetails) {
        // Assurez-vous d'avoir une entité Transporteur et les méthodes correspondantes dans le service
        acheteurDetails.setRole("ACHETEUR");
        Utilisateur savedUser = utilisateurService.saveOrUpdateProfile(acheteurDetails, jwt.getSubject());
        return ResponseEntity.ok(savedUser);
    }


    // 3. Fonctionnalité F1 ADMIN : Valider un nouvel utilisateur
    @PutMapping("/validate/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Seul l'Admin peut valider
    public ResponseEntity<Utilisateur> validateUser(@PathVariable UUID userId) {
        Utilisateur validatedUser = utilisateurService.validateUser(userId);
        return ResponseEntity.ok(validatedUser);
    }

    // 4. Exemple de consultation par l'Admin ou un autre service
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Utilisateur> getUserById(@PathVariable UUID userId) {
        return utilisateurService.findById(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // -----------------------------------------------------
    // ENDPOINTS DE TEST DES RÔLES (avec hasAuthority corrigé)
    // -----------------------------------------------------

    @GetMapping("/public")
    public String publicEndpoint() {
        return "Endpoint public accessible sans JWT";
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Utilisation cohérente
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Endpoint réservé aux ADMIN";
    }

    @PreAuthorize("hasAuthority('ROLE_ACHETEUR')") // Utilisation cohérente
    @GetMapping("/acheteur")
    public String acheteurEndpoint() {
        return "Endpoint réservé aux acheteur";
    }

    @PreAuthorize("hasAuthority('ROLE_PRODUCTEUR')") // Utilisation cohérente
    @GetMapping("/producteur")
    public String producteurEndpoint() {
        return "Endpoint réservé aux producteur";
    }

    @PreAuthorize("hasAuthority('ROLE_TRANSPORTEUR')") // Utilisation cohérente
    @GetMapping("/transporteur")
    public String transporteurEndpoint() {
        return "Endpoint réservé aux transporteur";
    }
}