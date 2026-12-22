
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

    // Create a new complaint
    @PostMapping
    public ResponseEntity<ComplaintResponse> create(
            Authentication auth,
            @Valid @RequestBody ComplaintCreateRequest request) {

        UUID userId = (UUID) auth.getPrincipal();

        ComplaintResponse response = service.create(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get complaints belonging to the logged-in user
    @GetMapping("/my")
    public ResponseEntity<PageResponse<ComplaintResponse>> myComplaints(
            Authentication auth,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        UUID userId = (UUID) auth.getPrincipal();

        return ResponseEntity.ok(
                service.getMyComplaints(userId, page, size)
        );
    }

    // Get a specific complaint belonging to the logged-in user
    @GetMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> myComplaint(
            Authentication auth,
            @PathVariable("id") UUID id) {

        UUID userId = (UUID) auth.getPrincipal();

        return ResponseEntity.ok(
                service.getMyComplaint(userId, id)
        );
    }

    // Update a complaint belonging to the logged-in user
    @PutMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> updateMy(
            Authentication auth,
            @PathVariable("id") UUID id,
            @Valid @RequestBody ComplaintUpdateRequest request) {

        UUID userId = (UUID) auth.getPrincipal();

        return ResponseEntity.ok(
                service.updateMyComplaint(userId, id, request)
        );
    }

    // Partially update a complaint belonging to the logged-in user
    @PatchMapping("/my/{id}")
    public ResponseEntity<ComplaintResponse> patchMy(
            Authentication auth,
            @PathVariable("id") UUID id,
            @Valid @RequestBody ComplaintUpdateRequest request) {

        return updateMy(auth, id, request);
    }

    // Get complaint by ID
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getById(
            Authentication auth,
            @PathVariable("id") UUID id) {

        UUID userId = (UUID) auth.getPrincipal();
        String role = (String) auth.getCredentials();

        return ResponseEntity.ok(
                service.getById(id, userId, role)
        );
    }

    // Search and filter complaints
    @GetMapping
    public ResponseEntity<PageResponse<ComplaintResponse>> search(
            @RequestParam(name = "status", required = false)
            ComplaintStatus status,

            @RequestParam(name = "category", required = false)
            ComplaintCategory category,

            @RequestParam(name = "priority", required = false)
            ComplaintPriority priority,

            @RequestParam(name = "search", required = false)
            String search,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "20")
            int size) {

        return ResponseEntity.ok(
                service.search(
                        status,
                        category,
                        priority,
                        search,
                        page,
                        size
                )
        );
    }

    // Get complaints assigned to the logged-in investigator
    @GetMapping("/assigned")
    public ResponseEntity<PageResponse<ComplaintResponse>> assigned(
            Authentication auth,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        UUID investigatorId = (UUID) auth.getPrincipal();

        return ResponseEntity.ok(
                service.getAssigned(investigatorId, page, size)
        );
    }

    // Update complaint status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(
            Authentication auth,
            @PathVariable("id") UUID id,
            @Valid @RequestBody ComplaintStatusUpdateRequest request) {

        String role = (String) auth.getCredentials();

        return ResponseEntity.ok(
                service.updateStatus(
                        id,
                        request.getStatus(),
                        role
                )
        );
    }

    // Assign complaint to an investigator
    @PatchMapping("/{id}/assign")
    public ResponseEntity<ComplaintResponse> assign(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ComplaintAssignmentRequest request) {

        return ResponseEntity.ok(
                service.assign(id, request.getInvestigatorId())
        );
    }
}
