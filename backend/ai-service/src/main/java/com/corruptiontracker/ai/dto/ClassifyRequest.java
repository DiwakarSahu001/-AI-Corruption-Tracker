package com.corruptiontracker.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClassifyRequest {
    @NotBlank @Size(max = 300)
    private String title;

    @NotBlank @Size(max = 10000)
    private String description;
}
