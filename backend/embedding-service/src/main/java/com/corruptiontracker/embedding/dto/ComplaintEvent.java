package com.corruptiontracker.embedding.dto;

import lombok.Data;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
public class ComplaintEvent {
    private UUID eventId;
    private String eventType;
    private int eventVersion;
    private Instant occurredAt;
    private String source;
    private String correlationId;
    private String aggregateType;
    private UUID aggregateId;
    private Map<String, Object> payload;
}
