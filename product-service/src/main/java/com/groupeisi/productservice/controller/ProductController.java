// src/main/java/com/groupeisi/productservice/controller/ProductController.java
package com.groupeisi.productservice.controller;

import com.groupeisi.productservice.entity.Lot;
import com.groupeisi.productservice.entity.LotStatus;
import com.groupeisi.productservice.entity.Product;
import com.groupeisi.productservice.repository.ProductRepository;
import com.groupeisi.productservice.service.LotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private LotService lotService;

    // A. Gestion des Références de Produits (Product) - Réservé à l'Admin

    // Créer une nouvelle référence de produit (ex: Mangue, Mil)
    @PostMapping("/reference")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Product> createProductReference(@RequestBody Product product) {
        return new ResponseEntity<>(productRepository.save(product), HttpStatus.CREATED);
    }

    // B. Gestion des Lots de Stock (Lot) - Réservé aux Producteurs

    // Déclaration d'un nouveau lot de stock par un Producteur (F1 Producteur)
    @PostMapping("/lots")
    @PreAuthorize("hasAuthority('ROLE_PRODUCTEUR')")
    public ResponseEntity<Lot> createNewLot(@AuthenticationPrincipal Jwt jwt, @RequestBody Lot lot) {
        // Sécurité : Assurer que le lot est associé au producteur authentifié
        UUID producteurId = UUID.fromString(jwt.getSubject());
        lot.setProducteurId(producteurId);

        Lot savedLot = lotService.createAndPublishLot(lot);
        return new ResponseEntity<>(savedLot, HttpStatus.CREATED);
    }

    // Consultation de mon propre stock (Producteur)
    @GetMapping("/my-lots")
    @PreAuthorize("hasAuthority('ROLE_PRODUCTEUR')")
    public ResponseEntity<List<Lot>> getMyLots(@AuthenticationPrincipal Jwt jwt) {
        UUID producteurId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(lotService.findLotsByProducteurId(producteurId));
    }

    // C. Catalogue - Ouvert aux Acheteurs et autres utilisateurs authentifiés

    // Consultation du catalogue de tous les produits disponibles (F1 Acheteur)
    @GetMapping("/catalogue")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Lot>> getAvailableCatalogue() {
        return ResponseEntity.ok(lotService.getAvailableCatalogue());
    }

    // Endpoint Inter-Service (peut être protégé par une clé API ou un rôle SERVICE_INTERNAL)
    // Utilisé par le Service Commandes
    @PutMapping("/lots/{lotId}/status/{newStatus}")
    @PreAuthorize("hasAuthority('ROLE_SERVICE_INTERNAL')")
    public ResponseEntity<Lot> updateLotStatus(@PathVariable UUID lotId, @PathVariable LotStatus newStatus) {
        // ... (la logique reste la même) ...
        Lot updatedLot = lotService.updateLotStatus(lotId, newStatus);
        return ResponseEntity.ok(updatedLot);
    }

    @PostMapping(value = "/lots", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('ROLE_PRODUCTEUR')")
    public ResponseEntity<Lot> createNewLot(@AuthenticationPrincipal Jwt jwt,
                                            @RequestPart("lot") String lotJson, // Le JSON du lot
                                            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        try {
            // Conversion du JSON string en objet Lot (nécessite ObjectMapper ou DTO)
            Lot lot = new ObjectMapper().readValue(lotJson, Lot.class);

            UUID producteurId = UUID.fromString(jwt.getSubject());
            lot.setProducteurId(producteurId);

            Lot savedLot = lotService.createAndPublishLot(lot, photo);
            return new ResponseEntity<>(savedLot, HttpStatus.CREATED);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Erreur de format de données ou d'upload de fichier.", e);
        }
    }
}