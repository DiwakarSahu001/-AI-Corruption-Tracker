package com.corruptiontracker.embedding.controller;

import com.corruptiontracker.embedding.dto.SearchRequest;
import com.corruptiontracker.embedding.dto.SearchResultItem;
import com.corruptiontracker.embedding.service.EmbeddingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/embeddings")
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    @PostMapping("/complaints/{complaintId}")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> generate(@PathVariable UUID complaintId,
                                                        HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        return ResponseEntity.ok(embeddingService.rebuild(complaintId, auth));
    }

    @GetMapping("/complaints/{complaintId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR','AUDITOR')")
    public ResponseEntity<Map<String, Object>> status(@PathVariable UUID complaintId) {
        return ResponseEntity.ok(embeddingService.status(complaintId));
    }

    @PostMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR','AUDITOR')")
    public ResponseEntity<List<SearchResultItem>> search(@Valid @RequestBody SearchRequest request) {
        return ResponseEntity.ok(embeddingService.search(request));
    }

    @PostMapping("/complaints/{complaintId}/rebuild")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> rebuild(@PathVariable UUID complaintId,
                                                       HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        return ResponseEntity.ok(embeddingService.rebuild(complaintId, auth));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    public ResponseEntity<Map<String, Object>> statistics() {
        return ResponseEntity.ok(embeddingService.statistics());
    }
}
