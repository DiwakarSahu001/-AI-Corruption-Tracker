package com.corruptiontracker.embedding.service;

import com.corruptiontracker.embedding.client.ComplaintServiceClient;
import com.corruptiontracker.embedding.client.GeminiEmbeddingClient;
import com.corruptiontracker.embedding.dto.SearchRequest;
import com.corruptiontracker.embedding.dto.SearchResultItem;
import com.corruptiontracker.embedding.repository.EmbeddingVectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final EmbeddingVectorRepository vectorRepository;
    private final GeminiEmbeddingClient embeddingClient;
    private final TextPreparationService textPrep;
    private final ComplaintServiceClient complaintClient;

    @Transactional
    public Map<String, Object> generateForComplaint(UUID complaintId, Map<String, Object> complaintData) {
        String sourceText = textPrep.prepare(complaintData);
        String hash = textPrep.sha256(sourceText);

        if (vectorRepository.existsActiveWithHash(complaintId, hash)) {
            log.info("Embedding unchanged for complaint {}", complaintId);
            Map<String, Object> status = vectorRepository.status(complaintId);
            Map<String, Object> result = new HashMap<>();
            result.put("complaintId", complaintId);
            result.put("status", "UNCHANGED");
            result.put("details", status);
            return result;
        }

        float[] vector = embeddingClient.embed(sourceText);
        UUID id = UUID.randomUUID();
        vectorRepository.insert(id, complaintId, sourceText, hash, vector,
                embeddingClient.getModel(), vector.length, "COMPLAINT", null);

        log.info("Embedding stored for complaint {} dims={}", complaintId, vector.length);
        Map<String, Object> result = new HashMap<>();
        result.put("complaintId", complaintId);
        result.put("status", "CREATED");
        result.put("embeddingModel", embeddingClient.getModel());
        result.put("embeddingDimensions", vector.length);
        return result;
    }

    @Transactional
    public Map<String, Object> generateFromEventPayload(Map<String, Object> payload) {
        UUID complaintId = UUID.fromString(payload.get("complaintId").toString());
        return generateForComplaint(complaintId, payload);
    }

    public Map<String, Object> status(UUID complaintId) {
        Map<String, Object> s = vectorRepository.status(complaintId);
        if (s == null) {
            return Map.of("complaintId", complaintId, "status", "NOT_FOUND");
        }
        Map<String, Object> out = new HashMap<>(s);
        out.put("status", "ACTIVE");
        return out;
    }

    public List<SearchResultItem> search(SearchRequest request) {
        float[] query = embeddingClient.embed(request.getQueryText());
        List<Map<String, Object>> rows = vectorRepository.searchSimilar(
                query, request.getTopK(), embeddingClient.getModel());
        List<SearchResultItem> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(SearchResultItem.builder()
                    .complaintId((UUID) row.get("complaint_id"))
                    .similarity(row.get("similarity") != null ? ((Number) row.get("similarity")).doubleValue() : 0)
                    .embeddingModel((String) row.get("embedding_model"))
                    .build());
        }
        return items;
    }

    public Map<String, Object> statistics() {
        return vectorRepository.statistics();
    }

    public Map<String, Object> rebuild(UUID complaintId, String authHeader) {
        Map<String, Object> complaint = complaintClient.getComplaint(authHeader, complaintId);
        return generateForComplaint(complaintId, complaint);
    }
}
