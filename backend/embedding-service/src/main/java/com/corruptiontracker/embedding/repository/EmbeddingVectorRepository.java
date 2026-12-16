package com.corruptiontracker.embedding.repository;

import com.corruptiontracker.embedding.client.GeminiEmbeddingClient;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmbeddingVectorRepository {

    private final JdbcTemplate jdbc;

    public void insert(UUID id, UUID complaintId, String sourceText, String contentHash,
                       float[] embedding, String model, int dims, String contentType, String metadata) {
        String vector = GeminiEmbeddingClient.toPgVectorLiteral(embedding);
        Instant now = Instant.now();
        // deactivate previous active rows
        jdbc.update("UPDATE complaint_embeddings SET active = false, updated_at = ? WHERE complaint_id = ? AND active = true",
                Timestamp.from(now), complaintId);
        jdbc.update("""
                INSERT INTO complaint_embeddings
                (id, complaint_id, source_text, content_hash, embedding, embedding_model, embedding_dimensions,
                 content_type, metadata, active, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?::vector, ?, ?, ?, ?, true, ?, ?)
                """,
                id, complaintId, sourceText, contentHash, vector, model, dims,
                contentType, metadata, Timestamp.from(now), Timestamp.from(now));
    }

    public boolean existsActiveWithHash(UUID complaintId, String contentHash) {
        Integer c = jdbc.queryForObject(
                "SELECT COUNT(*) FROM complaint_embeddings WHERE complaint_id = ? AND content_hash = ? AND active = true",
                Integer.class, complaintId, contentHash);
        return c != null && c > 0;
    }

    public Map<String, Object> status(UUID complaintId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT complaint_id, embedding_model, embedding_dimensions, active, created_at, updated_at
                FROM complaint_embeddings WHERE complaint_id = ? AND active = true LIMIT 1
                """, complaintId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> searchSimilar(float[] query, int topK, String model) {
        String vector = GeminiEmbeddingClient.toPgVectorLiteral(query);
        return jdbc.queryForList("""
                SELECT complaint_id, embedding_model, embedding_dimensions,
                       1 - (embedding <=> ?::vector) AS similarity
                FROM complaint_embeddings
                WHERE active = true AND embedding_model = ?
                ORDER BY embedding <=> ?::vector
                LIMIT ?
                """, vector, model, vector, topK);
    }

    public Map<String, Object> statistics() {
        Map<String, Object> stats = jdbc.queryForMap("""
                SELECT COUNT(*) AS total,
                       COUNT(*) FILTER (WHERE active) AS active_count,
                       COUNT(*) FILTER (WHERE NOT active) AS inactive_count
                FROM complaint_embeddings
                """);
        return stats;
    }
}
