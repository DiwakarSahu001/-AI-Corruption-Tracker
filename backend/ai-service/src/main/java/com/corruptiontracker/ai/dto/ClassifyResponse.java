package com.corruptiontracker.ai.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClassifyResponse {
    private String category;
    private String priority;
    private double confidence;
    private String summary;
    private String reasoning;
    private boolean aiGenerated;
    private String model;
}
