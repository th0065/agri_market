package com.groupeisi.traceabilityservice.controller;

import com.groupeisi.traceabilityservice.entity.TraceabilityRecord;
import com.groupeisi.traceabilityservice.service.TraceabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/traceability")
public class TraceabilityController {

    @Autowired
    private TraceabilityService traceabilityService;

    /**
     * GET /api/v1/traceability/record/{sourceId} : Récupérer un record par l'ID source (Lot ID, Doc ID).
     */
    @GetMapping("/record/{sourceId}")
    // L'accès doit être large pour permettre aux acheteurs de vérifier la traçabilité
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ACHETEUR', 'ROLE_PRODUCTEUR', 'ROLE_TRANSPORTEUR')")
    public ResponseEntity<TraceabilityRecord> getTraceabilityBySourceId(@PathVariable String sourceId,
                                                                        @RequestParam String eventType) {
        TraceabilityRecord record = traceabilityService.findRecordBySourceId(sourceId, eventType);

        if (record == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Aucun enregistrement de traçabilité trouvé pour l'ID source : " + sourceId + " et l'événement : " + eventType);
        }
        return ResponseEntity.ok(record);
    }

    /**
     * GET /api/v1/traceability/tx/{txHash} : Récupérer un record par le Hash de Transaction Blockchain.
     */
    @GetMapping("/tx/{txHash}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ACHETEUR', 'ROLE_PRODUCTEUR', 'ROLE_TRANSPORTEUR')")
    public ResponseEntity<TraceabilityRecord> getTraceabilityByTxHash(@PathVariable String txHash) {
        TraceabilityRecord record = traceabilityService.findRecordByTxHash(txHash);

        if (record == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Aucun enregistrement de traçabilité trouvé pour le Hash de transaction : " + txHash);
        }
        return ResponseEntity.ok(record);
    }
}