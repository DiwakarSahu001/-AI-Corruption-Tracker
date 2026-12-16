package com.corruptiontracker.user.controller;

import com.corruptiontracker.user.dto.*;
import com.corruptiontracker.user.entity.ProfileStatus;
import com.corruptiontracker.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService service;

    @Value("${internal.service.secret:change-me-internal-secret}")
    private String internalServiceSecret;

    // Internal endpoint – protected by shared secret header
    @PostMapping("/internal/profile")
    public ResponseEntity<UserProfileResponse> createInternal(
            @RequestHeader(value = "X-Internal-Secret", required = false) String secret,
            @Valid @RequestBody CreateUserProfileRequest request) {
        if (secret == null || !secret.equals(internalServiceSecret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> me(Authentication auth) {
        UUID authUserId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getByAuthUserId(authUserId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMe(Authentication auth,
                                                        @Valid @RequestBody UpdateUserProfileRequest request) {
        UUID authUserId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.updateMe(authUserId, request));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> patchMe(Authentication auth,
                                                       @Valid @RequestBody UpdateUserProfileRequest request) {
        return updateMe(auth, request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserProfileResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProfileStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.list(search, status, page, size));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileResponse> updateStatus(@PathVariable UUID id,
                                                            @Valid @RequestBody UpdateUserStatusRequest request) {
        return ResponseEntity.ok(service.updateStatus(id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
