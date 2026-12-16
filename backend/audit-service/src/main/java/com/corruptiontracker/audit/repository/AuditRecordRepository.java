package com.corruptiontracker.audit.repository;

import com.corruptiontracker.audit.entity.AuditRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AuditRecordRepository extends JpaRepository<AuditRecord, UUID> {

    boolean existsByEventId(UUID eventId);

    Optional<AuditRecord> findByEventId(UUID eventId);

    Page<AuditRecord> findByAggregateId(UUID aggregateId, Pageable pageable);

    Page<AuditRecord> findByEventType(String eventType, Pageable pageable);

    @Query("""
        SELECT a FROM AuditRecord a
        WHERE (:eventType IS NULL OR a.eventType = :eventType)
          AND (:aggregateId IS NULL OR a.aggregateId = :aggregateId)
          AND (:correlationId IS NULL OR a.correlationId = :correlationId)
          AND (:actorUserId IS NULL OR a.actorUserId = :actorUserId)
        """)
    Page<AuditRecord> search(@Param("eventType") String eventType,
                             @Param("aggregateId") UUID aggregateId,
                             @Param("correlationId") String correlationId,
                             @Param("actorUserId") UUID actorUserId,
                             Pageable pageable);
}
