package com.corruptiontracker.rag.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data @Builder
public class AskResponse {
    private UUID conversationId;
    private UUID messageId;
    private String answer;
    private List<SourceDto> sources;
    private int retrievedCount;
    private String modelName;
    private Instant createdAt;
}
