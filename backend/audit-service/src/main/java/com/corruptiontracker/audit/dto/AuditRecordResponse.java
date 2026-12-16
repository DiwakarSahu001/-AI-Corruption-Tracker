package com.corruptiontracker.audit.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class AuditRecordResponse {
    private UUID id;
    private UUID eventId;
    private String eventType;
    private Integer eventVersion;
    private String source;
    private String aggregateType;
    private UUID aggregateId;
    private UUID actorUserId;
    private String actorRole;
    private String action;
    private String description;
    private String oldValue;
    private String newValue;
    private String payload;
    private String correlationId;
    private Instant occurredAt;
    private Instant recordedAt;
}
