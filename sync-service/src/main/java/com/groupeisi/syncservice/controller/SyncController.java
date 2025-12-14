// src/main/java/com/groupeisi/syncservice/controller/SyncController.java
package com.groupeisi.syncservice.controller;

import com.groupeisi.syncservice.entity.DocumentMetadata;
import com.groupeisi.syncservice.repository.DocumentMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sync")
public class SyncController {

    @Autowired
    private DocumentMetadataRepository metadataRepository;

    // Endpoint pour la consultation interne du statut de synchro
    @GetMapping("/status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<DocumentMetadata>> getSyncStatus() {
        // Retourne les 100 derniers documents traités
        return ResponseEntity.ok(metadataRepository.findAll());
    }

    // Endpoint interne pour la vérification de l'API de réplication (si nécessaire)
    // POST /api/v1/sync (Ce serait un endpoint "webhook" si la synchro était initiée par un trigger externe)
    @PostMapping // L'endpoint principal du service, pour le statut ou le health check
    public ResponseEntity<String> syncCheck() {
        return ResponseEntity.ok("Synchronization service is running and listening to CouchDB Change Feed.");
    }
}