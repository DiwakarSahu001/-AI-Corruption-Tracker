package com.corruptiontracker.rag.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeminiChatClient {

    private final ObjectMapper objectMapper;
    private final RestClient.Builder restClientBuilder;

    @Value("${ai.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.gemini.chat-model:gemini-2.0-flash}")
    private String model;

    @Value("${ai.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String baseUrl;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String getModel() {
        return model;
    }

    public String chat(String systemPrompt, String userPrompt) {
        if (!isConfigured()) {
            return "AI provider is not configured (GEMINI_API_KEY missing). "
                    + "Based only on retrieved context, insufficient automated analysis can be generated. "
                    + "Please review the listed source complaints manually.";
        }
        String url = baseUrl + "/models/" + model + ":generateContent?key=" + apiKey;
        String combined = systemPrompt + "\n\n" + userPrompt;
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", combined)))),
                "generationConfig", Map.of("temperature", 0.2)
        );
        try {
            String response = restClientBuilder.build()
                    .post().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode text = objectMapper.readTree(response)
                    .path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (text.isMissingNode() || text.asText().isBlank()) {
                return "No response generated from the model.";
            }
            return text.asText();
        } catch (Exception e) {
            log.error("Gemini chat failed: {}", e.getMessage());
            return "Unable to generate an answer due to AI provider error. Please try again later.";
        }
    }
}
