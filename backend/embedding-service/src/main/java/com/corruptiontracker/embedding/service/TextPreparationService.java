package com.corruptiontracker.embedding.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
public class TextPreparationService {

    public String prepare(Map<String, Object> complaint) {
        String title = str(complaint.get("title"));
        String description = str(complaint.get("description"));
        String category = str(complaint.get("category"));
        String priority = str(complaint.get("priority"));

        StringBuilder sb = new StringBuilder();
        if (!title.isBlank()) sb.append("Title: ").append(title.trim()).append("\n");
        if (!description.isBlank()) sb.append("Description: ").append(description.trim()).append("\n");
        if (!category.isBlank()) sb.append("Category: ").append(category.trim()).append("\n");
        if (!priority.isBlank()) sb.append("Priority: ").append(priority.trim());
        return sb.toString().trim().replaceAll("\\s+", " ");
    }

    public String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(dig);
        } catch (Exception e) {
            throw new IllegalStateException("Hash failed", e);
        }
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
