package com.corruptiontracker.embedding.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SearchRequest {
    @NotBlank
    private String queryText;

    @Min(1) @Max(50)
    private int topK = 5;
}
