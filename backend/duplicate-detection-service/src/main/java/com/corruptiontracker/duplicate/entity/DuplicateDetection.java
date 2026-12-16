package com.corruptiontracker.duplicate.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "duplicate_detections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DuplicateDetection {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "complaint_id", nullable = false)
    private UUID complaintId;

    @Column(name = "processing_status", nullable = false, length = 40)
    private String processingStatus; // PROCESSING, COMPLETED, FAILED

    @Column(name = "candidate_count")
    private int candidateCount;

    @Column(name = "detection_model", length = 100)
    private String detectionModel;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
