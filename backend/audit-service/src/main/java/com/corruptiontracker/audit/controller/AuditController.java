package com.corruptiontracker.audit.controller;

import com.corruptiontracker.audit.dto.AuditRecordResponse;
import com.corruptiontracker.audit.dto.PageResponse;
import com.corruptiontracker.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<PageResponse<AuditRecordResponse>> search(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) UUID aggregateId,
            @RequestParam(required = false) String correlationId,
            @RequestParam(required = false) UUID actorUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(auditService.search(eventType, aggregateId, correlationId, actorUserId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditRecordResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(auditService.getById(id));
    }

    @GetMapping("/aggregate/{aggregateId}")
    public ResponseEntity<PageResponse<AuditRecordResponse>> byAggregate(
            @PathVariable UUID aggregateId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(auditService.getByAggregate(aggregateId, page, size));
    }
}
