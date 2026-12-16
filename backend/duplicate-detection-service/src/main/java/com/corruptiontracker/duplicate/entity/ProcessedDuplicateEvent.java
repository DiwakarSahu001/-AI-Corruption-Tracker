package com.corruptiontracker.duplicate.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_duplicate_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessedDuplicateEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "complaint_id")
    private UUID complaintId;

    @Column(name = "processing_status", length = 40)
    private String processingStatus;

    @CreationTimestamp
    @Column(name = "processed_at", nullable = false, updatable = false)
    private Instant processedAt;
}
