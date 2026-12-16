package com.corruptiontracker.embedding.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeminiEmbeddingClient {

    private final ObjectMapper objectMapper;
    private final RestClient.Builder restClientBuilder;

    @Value("${ai.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.gemini.embedding-model:text-embedding-004}")
    private String model;

    @Value("${ai.embedding.dimensions:768}")
    private int dimensions;

    @Value("${ai.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String baseUrl;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String getModel() {
        return model;
    }

    public int getDimensions() {
        return dimensions;
    }

    public float[] embed(String text) {
        if (!isConfigured()) {
            log.info("GEMINI_API_KEY missing – using deterministic mock embedding");
            return mockEmbedding(text);
        }
        String url = baseUrl + "/models/" + model + ":embedContent?key=" + apiKey;
        Map<String, Object> body = Map.of(
                "model", "models/" + model,
                "content", Map.of("parts", List.of(Map.of("text", text)))
        );
        try {
            String response = restClientBuilder.build()
                    .post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode values = objectMapper.readTree(response).path("embedding").path("values");
            if (!values.isArray() || values.isEmpty()) {
                throw new IllegalStateException("Empty embedding from Gemini");
            }
            float[] vector = new float[values.size()];
            for (int i = 0; i < values.size(); i++) {
                vector[i] = (float) values.get(i).asDouble();
            }
            if (vector.length != dimensions) {
                log.warn("Dimension mismatch: expected {}, got {}", dimensions, vector.length);
            }
            validate(vector);
            return vector;
        } catch (Exception e) {
            log.error("Gemini embedding failed: {}", e.getMessage());
            throw new RuntimeException("Embedding provider error: " + e.getMessage(), e);
        }
    }

    private float[] mockEmbedding(String text) {
        // Deterministic pseudo-vector for local/dev without API key
        Random r = new Random(text.hashCode());
        float[] v = new float[dimensions];
        for (int i = 0; i < dimensions; i++) {
            v[i] = (r.nextFloat() * 2) - 1;
        }
        // L2 normalize
        double norm = 0;
        for (float f : v) norm += f * f;
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < v.length; i++) v[i] = (float) (v[i] / norm);
        }
        return v;
    }

    private void validate(float[] v) {
        if (v == null || v.length == 0) throw new IllegalArgumentException("Empty vector");
        for (float f : v) {
            if (!Float.isFinite(f)) throw new IllegalArgumentException("Non-finite vector value");
        }
    }

    public static String toPgVectorLiteral(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        sb.append(']');
        return sb.toString();
    }
}
