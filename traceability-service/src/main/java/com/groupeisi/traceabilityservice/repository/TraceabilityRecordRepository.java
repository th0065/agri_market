package com.groupeisi.traceabilityservice.repository;

import com.groupeisi.traceabilityservice.entity.TraceabilityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TraceabilityRecordRepository extends JpaRepository<TraceabilityRecord, UUID> {
    Optional<TraceabilityRecord> findBySourceIdAndEventType(String sourceId, String eventType);
    Optional<TraceabilityRecord> findByTxHash(String txHash);
}