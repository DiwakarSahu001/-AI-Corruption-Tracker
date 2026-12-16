package com.corruptiontracker.rag.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "investigation_message_sources")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InvestigationMessageSource {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "message_id", nullable = false)
    private UUID messageId;

    @Column(name = "complaint_id", nullable = false)
    private UUID complaintId;

    @Column(name = "complaint_number", length = 30)
    private String complaintNumber;

    @Column(name = "relevance_score")
    private Double relevanceScore;

    @Column(length = 300)
    private String title;
}
