package com.corruptiontracker.complaint.controller;

import com.corruptiontracker.complaint.dto.*;
import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import com.corruptiontracker.complaint.enums.ComplaintStatus;
import com.corruptiontracker.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService service;

    @PostMapping
    public ResponseEntity<ComplaintResponse> create(Authentication auth,
                                                    @Valid @RequestBody ComplaintCreateRequest request) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(userId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<PageResponse<ComplaintResponse>> myComplaints(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getMyComplaints(userId, page, size));
    }

    @GetMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> myComplaint(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getMyComplaint(userId, id));
    }

    @PutMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> updateMy(Authentication auth, @PathVariable UUID id,
                                                      @Valid @RequestBody ComplaintUpdateRequest request) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.updateMyComplaint(userId, id, request));
    }

    @PatchMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> patchMy(Authentication auth, @PathVariable UUID id,
                                                     @Valid @RequestBody ComplaintUpdateRequest request) {
        return updateMy(auth, id, request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getById(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        String role = (String) auth.getCredentials();
        return ResponseEntity.ok(service.getById(id, userId, role));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ComplaintResponse>> search(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false) ComplaintCategory category,
            @RequestParam(required = false) ComplaintPriority priority,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.search(status, category, priority, search, page, size));
    }

    @GetMapping("/assigned")
    public ResponseEntity<PageResponse<ComplaintResponse>> assigned(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID investigatorId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getAssigned(investigatorId, page, size));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(Authentication auth, @PathVariable UUID id,
                                                          @Valid @RequestBody ComplaintStatusUpdateRequest request) {
        String role = (String) auth.getCredentials();
        return ResponseEntity.ok(service.updateStatus(id, request.getStatus(), role));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ComplaintResponse> assign(@PathVariable UUID id,
                                                    @Valid @RequestBody ComplaintAssignmentRequest request) {
        return ResponseEntity.ok(service.assign(id, request.getInvestigatorId()));
    }
}
