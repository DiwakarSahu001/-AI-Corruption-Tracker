package com.corruptiontracker.rag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class AskRequest {
    private UUID conversationId;

    @NotBlank
    @Size(min = 3, max = 2000)
    private String question;

    private Integer topK;
}
