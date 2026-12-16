package com.corruptiontracker.complaint.event;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class ComplaintEvent {
    private UUID eventId;
    private String eventType;
    private int eventVersion;
    private Instant occurredAt;
    private String source;
    private String correlationId;
    private String aggregateType;
    private UUID aggregateId;
    private ComplaintEventPayload payload;
}
