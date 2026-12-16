package com.corruptiontracker.duplicate.controller;

import com.corruptiontracker.duplicate.entity.DuplicateCandidate;
import com.corruptiontracker.duplicate.service.DuplicateDetectionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/duplicates")
@RequiredArgsConstructor
public class DuplicateController {

    private final DuplicateDetectionService service;

    @PostMapping("/complaints/{complaintId}/detect")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> detect(@PathVariable UUID complaintId, HttpServletRequest req) {
        return ResponseEntity.ok(service.detectManually(complaintId, req.getHeader("Authorization")));
    }

    @GetMapping("/complaints/{complaintId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR','AUDITOR')")
    public ResponseEntity<Map<String, Object>> status(@PathVariable UUID complaintId) {
        return ResponseEntity.ok(service.status(complaintId));
    }

    @GetMapping("/complaints/{complaintId}")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR','AUDITOR')")
    public ResponseEntity<List<DuplicateCandidate>> candidates(@PathVariable UUID complaintId) {
        return ResponseEntity.ok(service.candidatesForComplaint(complaintId));
    }

    @PatchMapping("/candidates/{candidateId}/review")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<DuplicateCandidate> review(Authentication auth,
                                                     @PathVariable UUID candidateId,
                                                     @RequestBody Map<String, String> body) {
        UUID reviewer = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.review(candidateId, reviewer,
                body.get("reviewStatus"), body.get("reviewComment")));
    }

    @GetMapping("/reviews/pending")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Page<DuplicateCandidate>> pending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.pendingReviews(page, size));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    public ResponseEntity<Map<String, Object>> statistics() {
        return ResponseEntity.ok(service.statistics());
    }
}
