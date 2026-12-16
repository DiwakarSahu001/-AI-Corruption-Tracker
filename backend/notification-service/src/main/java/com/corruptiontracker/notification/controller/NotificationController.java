package com.corruptiontracker.notification.controller;

import com.corruptiontracker.notification.dto.*;
import com.corruptiontracker.notification.enums.NotificationType;
import com.corruptiontracker.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @GetMapping("/my")
    public ResponseEntity<PageResponse<NotificationResponse>> my(
            Authentication auth,
            @RequestParam(required = false) Boolean isRead,
            @RequestParam(required = false) NotificationType type,
            @RequestParam(required = false) UUID complaintId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getMyNotifications(userId, isRead, type, complaintId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getById(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.getById(id, userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(Authentication auth, @PathVariable UUID id) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.markRead(id, userId));
    }

    @PatchMapping("/my/read-all")
    public ResponseEntity<Void> markAllRead(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        service.markAllRead(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my/unread-count")
    public ResponseEntity<UnreadCountResponse> unreadCount(Authentication auth) {
        UUID userId = (UUID) auth.getPrincipal();
        return ResponseEntity.ok(service.unreadCount(userId));
    }
}
