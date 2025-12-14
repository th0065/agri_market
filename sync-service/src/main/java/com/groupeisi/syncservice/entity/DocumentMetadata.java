// src/main/java/com/groupeisi/syncservice/entity/DocumentMetadata.java
package com.groupeisi.syncservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "document_metadata")
@Data
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "couchdb_doc_id", unique = true, nullable = false)
    private String couchDbDocId; // L'ID CouchDB (ex: lot-12345)

    @NotNull
    @Column(name = "couchdb_rev", nullable = false)
    private String couchDbRev; // La révision courante (_rev)

    @Column(name = "document_type")
    private String documentType; // Ex: lot, produit, utilisateur

    @Column(name = "last_seq")
    private String lastSeq; // Le numéro de séquence du dernier changement traité (pour redémarrage)

    @Column(name = "date_processed", nullable = false)
    private ZonedDateTime dateProcessed = ZonedDateTime.now();
}