package com.groupeisi.traceabilityservice.service;

import com.groupeisi.traceabilityservice.entity.TraceabilityRecord;
import com.groupeisi.traceabilityservice.repository.TraceabilityRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TraceabilityService {

    @Autowired
    private TraceabilityRecordRepository recordRepository;

    @Autowired
    private BlockchainService blockchainService;

    /**
     * Traite un événement de traçabilité, l'ancre sur la blockchain et persiste le record.
     */
    @Transactional
    public TraceabilityRecord processAndAnchorEvent(String sourceId, String eventType, String payload) {

        // 1. Ancrage sur la Blockchain
        String txHash = blockchainService.anchorData(payload);

        if (txHash == null) {
            // Marquer l'échec et permettre une re-tentative via un autre mécanisme (ex: Scheduler)
            throw new RuntimeException("Échec de l'ancrage blockchain pour l'événement: " + eventType);
        }

        // 2. Persistance dans la base de données locale (preuve d'ancrage)
        TraceabilityRecord record = new TraceabilityRecord();
        record.setSourceId(sourceId);
        record.setEventType(eventType);
        record.setDataPayload(payload);
        record.setTxHash(txHash);
        record.setAnchorStatus("SUCCESS");

        return recordRepository.save(record);
    }

    public TraceabilityRecord findRecordBySourceId(String sourceId, String eventType) {
        return recordRepository.findBySourceIdAndEventType(sourceId, eventType)
                .orElse(null);
    }

    public TraceabilityRecord findRecordByTxHash(String txHash) {
        return recordRepository.findByTxHash(txHash)
                .orElse(null);
    }
}