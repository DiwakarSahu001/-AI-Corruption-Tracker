package com.corruptiontracker.rag.dto;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class SourceDto {
    private UUID complaintId;
    private String complaintNumber;
    private String title;
    private Double relevanceScore;
}
