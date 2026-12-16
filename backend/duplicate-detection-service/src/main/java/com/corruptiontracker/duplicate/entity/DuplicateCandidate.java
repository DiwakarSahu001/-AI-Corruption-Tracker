package com.corruptiontracker.duplicate.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "duplicate_candidates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"detection_id", "candidate_complaint_id"})
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DuplicateCandidate {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "detection_id", nullable = false)
    private UUID detectionId;

    @Column(name = "source_complaint_id", nullable = false)
    private UUID sourceComplaintId;

    @Column(name = "candidate_complaint_id", nullable = false)
    private UUID candidateComplaintId;

    @Column(name = "semantic_similarity")
    private Double semanticSimilarity;

    @Column(name = "final_similarity_score")
    private Double finalSimilarityScore;

    @Column(name = "similarity_level", length = 30)
    private String similarityLevel; // HIGH, MEDIUM, LOW

    @Column(name = "evaluation_metadata", columnDefinition = "TEXT")
    private String evaluationMetadata;

    @Column(name = "review_status", length = 40)
    private String reviewStatus; // PENDING_REVIEW, CONFIRMED_DUPLICATE, NOT_DUPLICATE, DISMISSED

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_comment", length = 1000)
    private String reviewComment;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
