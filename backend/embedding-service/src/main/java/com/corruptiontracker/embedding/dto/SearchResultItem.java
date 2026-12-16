package com.corruptiontracker.embedding.dto;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class SearchResultItem {
    private UUID complaintId;
    private double similarity;
    private String embeddingModel;
}
