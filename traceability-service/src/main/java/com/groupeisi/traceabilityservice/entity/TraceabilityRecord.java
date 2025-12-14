package com.groupeisi.traceabilityservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
@Table(name = "traceability_record")
@Data
public class TraceabilityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "source_id")
    private String sourceId; // Lot ID ou Document ID

    @NotNull
    @Column(name = "event_type")
    private String eventType; // LOT_READY, DATA_SYNCHRONIZED_LOT, etc.

    @Column(name = "data_payload", columnDefinition = "TEXT")
    private String dataPayload;

    @NotNull
    @Column(name = "tx_hash", unique = true, columnDefinition = "TEXT")
    private String txHash; // Le Hash de la transaction Blockchain

    @Column(name = "anchor_status")
    private String anchorStatus; // SUCCESS, PENDING, FAILED

    private ZonedDateTime dateAnchored = ZonedDateTime.now();
}