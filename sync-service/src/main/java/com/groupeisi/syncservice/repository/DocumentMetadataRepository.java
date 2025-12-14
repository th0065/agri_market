// src/main/java/com/groupeisi/syncservice/repository/DocumentMetadataRepository.java
package com.groupeisi.syncservice.repository;

import com.groupeisi.syncservice.entity.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, UUID> {

    Optional<DocumentMetadata> findByCouchDbDocId(String couchDbDocId);

    // Récupérer le dernier sequence number traité pour la reprise
    Optional<DocumentMetadata> findTopByOrderByLastSeqDesc();
}