package com.corruptiontracker.duplicate.service;

import com.corruptiontracker.duplicate.client.ComplaintServiceClient;
import com.corruptiontracker.duplicate.client.EmbeddingServiceClient;
import com.corruptiontracker.duplicate.entity.DuplicateCandidate;
import com.corruptiontracker.duplicate.entity.DuplicateDetection;
import com.corruptiontracker.duplicate.entity.ProcessedDuplicateEvent;
import com.corruptiontracker.duplicate.repository.DuplicateCandidateRepository;
import com.corruptiontracker.duplicate.repository.DuplicateDetectionRepository;
import com.corruptiontracker.duplicate.repository.ProcessedDuplicateEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DuplicateDetectionService {

    private final DuplicateDetectionRepository detectionRepository;
    private final DuplicateCandidateRepository candidateRepository;
    private final ProcessedDuplicateEventRepository processedEventRepository;
    private final EmbeddingServiceClient embeddingClient;
    private final ComplaintServiceClient complaintClient;

    @Value("${app.duplicate.top-k:10}")
    private int topK;

    @Value("${app.duplicate.high-threshold:0.90}")
    private double highThreshold;

    @Value("${app.duplicate.medium-threshold:0.75}")
    private double mediumThreshold;

    @Transactional
    public void processEvent(UUID eventId, UUID complaintId, Map<String, Object> payload, String systemAuth) {
        if (eventId != null && processedEventRepository.existsByEventId(eventId)) {
            log.info("Duplicate event ignored: {}", eventId);
            return;
        }

        DuplicateDetection detection = detectionRepository.save(DuplicateDetection.builder()
                .complaintId(complaintId)
                .processingStatus("PROCESSING")
                .candidateCount(0)
                .detectionModel("embedding-similarity-v1")
                .build());

        try {
            // Ensure embedding exists
            try {
                embeddingClient.generate(systemAuth, complaintId);
            } catch (Exception e) {
                log.warn("Embedding generate soft-fail for {}: {}", complaintId, e.getMessage());
            }

            Map<String, Object> source = payload != null ? payload : Collections.emptyMap();
            String queryText = buildQueryText(source);

            List<Map<String, Object>> similar = embeddingClient.search(systemAuth, Map.of(
                    "queryText", queryText.isBlank() ? "complaint" : queryText,
                    "topK", topK
            ));

            int count = 0;
            if (similar != null) {
                for (Map<String, Object> hit : similar) {
                    Object cidObj = hit.get("complaintId") != null ? hit.get("complaintId") : hit.get("complaint_id");
                    if (cidObj == null) continue;
                    UUID candidateId = UUID.fromString(cidObj.toString());
                    if (candidateId.equals(complaintId)) continue; // exclude self

                    double semantic = hit.get("similarity") != null
                            ? ((Number) hit.get("similarity")).doubleValue() : 0.0;

                    // Category boost if available
                    double finalScore = semantic;
                    String level = classify(finalScore);

                    if (finalScore < mediumThreshold) continue; // ignore weak matches

                    candidateRepository.save(DuplicateCandidate.builder()
                            .detectionId(detection.getId())
                            .sourceComplaintId(complaintId)
                            .candidateComplaintId(candidateId)
                            .semanticSimilarity(semantic)
                            .finalSimilarityScore(finalScore)
                            .similarityLevel(level)
                            .reviewStatus("PENDING_REVIEW")
                            .evaluationMetadata("{\"semantic\":" + semantic + "}")
                            .build());
                    count++;
                }
            }

            detection.setCandidateCount(count);
            detection.setProcessingStatus("COMPLETED");
            detection.setProcessedAt(Instant.now());
            detectionRepository.save(detection);

            if (eventId != null) {
                try {
                    processedEventRepository.save(ProcessedDuplicateEvent.builder()
                            .eventId(eventId)
                            .complaintId(complaintId)
                            .processingStatus("COMPLETED")
                            .build());
                } catch (DataIntegrityViolationException ignored) {}
            }
            log.info("Duplicate detection completed for {} candidates={}", complaintId, count);
        } catch (Exception e) {
            detection.setProcessingStatus("FAILED");
            detection.setFailureReason(e.getMessage() != null && e.getMessage().length() > 500
                    ? e.getMessage().substring(0, 500) : e.getMessage());
            detectionRepository.save(detection);
            log.error("Duplicate detection failed for {}: {}", complaintId, e.getMessage());
            throw e;
        }
    }

    @Transactional
    public Map<String, Object> detectManually(UUID complaintId, String auth) {
        Map<String, Object> complaint = complaintClient.getComplaint(auth, complaintId);
        processEvent(null, complaintId, complaint, auth);
        return status(complaintId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> status(UUID complaintId) {
        return detectionRepository.findFirstByComplaintIdOrderByCreatedAtDesc(complaintId)
                .map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("complaintId", d.getComplaintId());
                    m.put("processingStatus", d.getProcessingStatus());
                    m.put("candidateCount", d.getCandidateCount());
                    m.put("processedAt", d.getProcessedAt());
                    m.put("detectionId", d.getId());
                    return m;
                })
                .orElse(Map.of("complaintId", complaintId, "processingStatus", "NOT_CHECKED"));
    }

    @Transactional(readOnly = true)
    public List<DuplicateCandidate> candidatesForComplaint(UUID complaintId) {
        return candidateRepository.findBySourceComplaintId(complaintId);
    }

    @Transactional
    public DuplicateCandidate review(UUID candidateId, UUID reviewerId, String status, String comment) {
        DuplicateCandidate c = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));
        Set<String> allowed = Set.of("CONFIRMED_DUPLICATE", "NOT_DUPLICATE", "DISMISSED", "PENDING_REVIEW");
        if (!allowed.contains(status)) {
            throw new RuntimeException("Invalid review status");
        }
        c.setReviewStatus(status);
        c.setReviewedBy(reviewerId);
        c.setReviewedAt(Instant.now());
        c.setReviewComment(comment);
        return candidateRepository.save(c);
    }

    @Transactional(readOnly = true)
    public Page<DuplicateCandidate> pendingReviews(int page, int size) {
        return candidateRepository.findByReviewStatus("PENDING_REVIEW",
                PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> statistics() {
        long total = detectionRepository.count();
        long candidates = candidateRepository.count();
        long pending = candidateRepository.findByReviewStatus("PENDING_REVIEW", PageRequest.of(0, 1)).getTotalElements();
        return Map.of(
                "totalDetections", total,
                "totalCandidates", candidates,
                "pendingReviews", pending
        );
    }

    private String classify(double score) {
        if (score >= highThreshold) return "HIGH_SIMILARITY";
        if (score >= mediumThreshold) return "MEDIUM_SIMILARITY";
        return "LOW_SIMILARITY";
    }

    private String buildQueryText(Map<String, Object> c) {
        String title = c.get("title") != null ? c.get("title").toString() : "";
        String desc = c.get("description") != null ? c.get("description").toString() : "";
        return (title + " " + desc).trim();
    }
}
