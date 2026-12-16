package com.corruptiontracker.ai.service;

import com.corruptiontracker.ai.client.GeminiClient;
import com.corruptiontracker.ai.dto.ClassifyRequest;
import com.corruptiontracker.ai.dto.ClassifyResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplaintClassificationService {

    private static final Set<String> CATEGORIES = Set.of(
            "BRIBERY", "FRAUD", "EMBEZZLEMENT", "ABUSE_OF_POWER", "CORRUPTION",
            "NEPOTISM", "FORGERY", "MONEY_LAUNDERING", "PROCUREMENT_FRAUD", "DISCRIMINATION", "OTHER"
    );
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");

    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public ClassifyResponse classify(ClassifyRequest request) {
        if (geminiClient.isConfigured()) {
            try {
                return classifyWithGemini(request);
            } catch (Exception e) {
                log.warn("Gemini classification failed, using fallback: {}", e.getMessage());
                return fallback(request);
            }
        }
        log.info("GEMINI_API_KEY not set – using rule-based fallback classification");
        return fallback(request);
    }

    private ClassifyResponse classifyWithGemini(ClassifyRequest request) throws Exception {
        String prompt = """
                You are an AI assistant that classifies corruption complaints for a government anti-corruption platform.
                AI is decision-SUPPORT only. Never make final legal or disciplinary decisions.

                Allowed categories (pick exactly one):
                BRIBERY, FRAUD, EMBEZZLEMENT, ABUSE_OF_POWER, CORRUPTION, NEPOTISM, FORGERY, MONEY_LAUNDERING, PROCUREMENT_FRAUD, DISCRIMINATION, OTHER

                Allowed priorities (pick exactly one):
                LOW, MEDIUM, HIGH, CRITICAL

                Analyze financial impact, public impact, urgency, and severity from the text only.
                Do not invent facts not present in the complaint.

                Return ONLY valid JSON with fields:
                {
                  "category": "...",
                  "priority": "...",
                  "confidence": 0.0 to 1.0,
                  "summary": "one short sentence",
                  "reasoning": "brief explanation"
                }

                Complaint title: %s
                Complaint description: %s
                """.formatted(request.getTitle(), request.getDescription());

        String raw = geminiClient.generate(prompt);
        // Strip markdown fences if present
        raw = raw.replace("```json", "").replace("```", "").trim();
        JsonNode node = objectMapper.readTree(raw);

        String category = normalizeCategory(node.path("category").asText("OTHER"));
        String priority = normalizePriority(node.path("priority").asText("MEDIUM"));
        double confidence = node.path("confidence").asDouble(0.7);
        confidence = Math.max(0.0, Math.min(1.0, confidence));

        return ClassifyResponse.builder()
                .category(category)
                .priority(priority)
                .confidence(confidence)
                .summary(node.path("summary").asText(""))
                .reasoning(node.path("reasoning").asText(""))
                .aiGenerated(true)
                .model(geminiClient.getModel())
                .build();
    }

    private ClassifyResponse fallback(ClassifyRequest request) {
        String text = (request.getTitle() + " " + request.getDescription()).toLowerCase(Locale.ROOT);
        String category = "OTHER";
        String priority = "MEDIUM";
        double confidence = 0.45;

        if (text.contains("bribe") || text.contains("bribery") || text.contains("kickback")) {
            category = "BRIBERY";
            confidence = 0.75;
        } else if (text.contains("embezzl") || text.contains("misappropriat")) {
            category = "EMBEZZLEMENT";
            confidence = 0.7;
        } else if (text.contains("fraud") || text.contains("scam")) {
            category = "FRAUD";
            confidence = 0.7;
        } else if (text.contains("nepotism") || text.contains("favouritism") || text.contains("favoritism")) {
            category = "NEPOTISM";
            confidence = 0.65;
        } else if (text.contains("forgery") || text.contains("forged")) {
            category = "FORGERY";
            confidence = 0.7;
        } else if (text.contains("procurement") || text.contains("tender")) {
            category = "PROCUREMENT_FRAUD";
            confidence = 0.65;
        } else if (text.contains("money laundering") || text.contains("launder")) {
            category = "MONEY_LAUNDERING";
            confidence = 0.7;
        } else if (text.contains("discriminat")) {
            category = "DISCRIMINATION";
            confidence = 0.65;
        } else if (text.contains("abuse of power") || text.contains("abuse of authority")) {
            category = "ABUSE_OF_POWER";
            confidence = 0.7;
        } else if (text.contains("corrupt")) {
            category = "CORRUPTION";
            confidence = 0.6;
        }

        if (text.contains("critical") || text.contains("urgent") || text.contains("life") || text.contains("crore") || text.contains("million")) {
            priority = "CRITICAL";
        } else if (text.contains("high") || text.contains("serious") || text.contains("large amount")) {
            priority = "HIGH";
        } else if (text.contains("minor") || text.contains("low")) {
            priority = "LOW";
        }

        return ClassifyResponse.builder()
                .category(category)
                .priority(priority)
                .confidence(confidence)
                .summary("Rule-based classification of the complaint text.")
                .reasoning("Fallback classifier used because Gemini was unavailable or not configured.")
                .aiGenerated(false)
                .model("rule-based-fallback")
                .build();
    }

    private String normalizeCategory(String value) {
        if (value == null) return "OTHER";
        String v = value.trim().toUpperCase(Locale.ROOT).replace(" ", "_");
        return CATEGORIES.contains(v) ? v : "OTHER";
    }

    private String normalizePriority(String value) {
        if (value == null) return "MEDIUM";
        String v = value.trim().toUpperCase(Locale.ROOT);
        return PRIORITIES.contains(v) ? v : "MEDIUM";
    }
}
