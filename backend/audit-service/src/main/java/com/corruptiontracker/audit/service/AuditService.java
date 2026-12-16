package com.corruptiontracker.audit.service;

import com.corruptiontracker.audit.dto.*;
import com.corruptiontracker.audit.entity.AuditRecord;
import com.corruptiontracker.audit.repository.AuditRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditRecordRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processComplaintEvent(ComplaintEvent event) {
        if (event.getEventId() == null) {
            log.warn("Audit: event missing eventId – skipping");
            return;
        }
        if (repository.existsByEventId(event.getEventId())) {
            log.info("Audit: duplicate event ignored eventId={}", event.getEventId());
            return;
        }

        String payloadJson = null;
        try {
            payloadJson = objectMapper.writeValueAsString(event.getPayload());
        } catch (Exception e) {
            log.warn("Could not serialize payload for eventId={}", event.getEventId());
        }

        String action = event.getEventType() != null ? event.getEventType() : "UNKNOWN";
        String description = buildDescription(event);

        AuditRecord record = AuditRecord.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .eventVersion(event.getEventVersion())
                .source(event.getSource() != null ? event.getSource() : "UNKNOWN")
                .aggregateType(event.getAggregateType())
                .aggregateId(event.getAggregateId())
                .action(action)
                .description(description)
                .newValue(event.getPayload() != null ? event.getPayload().getStatus() : null)
                .payload(payloadJson)
                .correlationId(event.getCorrelationId())
                .occurredAt(event.getOccurredAt() != null ? event.getOccurredAt() : Instant.now())
                .build();

        // Try to extract actor from payload if present (complainant for created, etc.)
        if (event.getPayload() != null && event.getPayload().getComplainantUserId() != null) {
            if ("COMPLAINT_CREATED".equals(event.getEventType())) {
                record.setActorUserId(event.getPayload().getComplainantUserId());
            }
        }

        try {
            repository.save(record);
            log.info("Audit record saved: eventId={}, eventType={}, aggregateId={}",
                    event.getEventId(), event.getEventType(), event.getAggregateId());
        } catch (DataIntegrityViolationException e) {
            log.info("Audit: concurrent duplicate eventId={} handled", event.getEventId());
        }
    }

    private String buildDescription(ComplaintEvent event) {
        if (event.getPayload() == null) return event.getEventType();
        String num = event.getPayload().getComplaintNumber();
        return switch (event.getEventType() != null ? event.getEventType() : "") {
            case "COMPLAINT_CREATED" -> "Complaint " + num + " created";
            case "COMPLAINT_UPDATED" -> "Complaint " + num + " updated";
            case "COMPLAINT_STATUS_CHANGED" -> "Complaint " + num + " status changed to " + event.getPayload().getStatus();
            case "COMPLAINT_ASSIGNED" -> "Complaint " + num + " assigned";
            case "COMPLAINT_RESOLVED" -> "Complaint " + num + " resolved";
            case "COMPLAINT_REJECTED" -> "Complaint " + num + " rejected";
            case "COMPLAINT_CLOSED" -> "Complaint " + num + " closed";
            default -> event.getEventType();
        };
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditRecordResponse> search(String eventType, UUID aggregateId,
                                                    String correlationId, UUID actorUserId,
                                                    int page, int size) {
        size = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt"));
        Page<AuditRecord> result = repository.search(eventType, aggregateId, correlationId, actorUserId, pageable);
        return PageResponse.<AuditRecordResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public AuditRecordResponse getById(UUID id) {
        AuditRecord r = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit record not found"));
        return toResponse(r);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditRecordResponse> getByAggregate(UUID aggregateId, int page, int size) {
        size = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt"));
        Page<AuditRecord> result = repository.findByAggregateId(aggregateId, pageable);
        return PageResponse.<AuditRecordResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    private AuditRecordResponse toResponse(AuditRecord r) {
        return AuditRecordResponse.builder()
                .id(r.getId())
                .eventId(r.getEventId())
                .eventType(r.getEventType())
                .eventVersion(r.getEventVersion())
                .source(r.getSource())
                .aggregateType(r.getAggregateType())
                .aggregateId(r.getAggregateId())
                .actorUserId(r.getActorUserId())
                .actorRole(r.getActorRole())
                .action(r.getAction())
                .description(r.getDescription())
                .oldValue(r.getOldValue())
                .newValue(r.getNewValue())
                .payload(r.getPayload())
                .correlationId(r.getCorrelationId())
                .occurredAt(r.getOccurredAt())
                .recordedAt(r.getRecordedAt())
                .build();
    }
}
