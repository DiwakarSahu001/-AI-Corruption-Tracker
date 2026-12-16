package com.corruptiontracker.rag.controller;

import com.corruptiontracker.rag.dto.AskRequest;
import com.corruptiontracker.rag.dto.AskResponse;
import com.corruptiontracker.rag.entity.InvestigationConversation;
import com.corruptiontracker.rag.service.RagService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    @PostMapping("/ask")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<AskResponse> ask(Authentication auth,
                                           @Valid @RequestBody AskRequest request,
                                           HttpServletRequest http) {
        UUID userId = (UUID) auth.getPrincipal();
        String authorization = http.getHeader("Authorization");
        return ResponseEntity.ok(ragService.ask(userId, authorization, request));
    }

    @PostMapping("/conversations")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<InvestigationConversation> create(Authentication auth,
                                                            @RequestBody(required = false) Map<String, String> body) {
        UUID userId = (UUID) auth.getPrincipal();
        String title = body != null ? body.get("title") : null;
        return ResponseEntity.ok(ragService.createConversation(userId, title));
    }

    @GetMapping("/conversations")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Page<InvestigationConversation>> list(Authentication auth,
                                                                @RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ragService.listConversations(userId, page, size));
    }

    @GetMapping("/conversations/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Map<String, Object>> get(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(ragService.getConversation(userId, id));
    }

    @DeleteMapping("/conversations/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGATOR')")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        ragService.deleteConversation(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "rag-service"));
    }
}
