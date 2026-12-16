package com.corruptiontracker.notification.service;

import com.corruptiontracker.notification.client.UserServiceClient;
import com.corruptiontracker.notification.dto.*;
import com.corruptiontracker.notification.entity.Notification;
import com.corruptiontracker.notification.entity.ProcessedEvent;
import com.corruptiontracker.notification.enums.NotificationChannel;
import com.corruptiontracker.notification.enums.NotificationStatus;
import com.corruptiontracker.notification.enums.NotificationType;
import com.corruptiontracker.notification.repository.NotificationRepository;
import com.corruptiontracker.notification.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final NotificationTemplateService templateService;
    private final EmailNotificationService emailService;
    private final UserServiceClient userServiceClient;

    @Value("${internal.service.secret:change-me-internal-secret}")
    private String internalSecret;

    @Transactional
    public void processComplaintEvent(ComplaintEvent event) {
        if (event.getEventId() == null || event.getPayload() == null) {
            log.warn("Invalid event received – missing eventId or payload");
            return;
        }

        if (processedEventRepository.existsByEventId(event.getEventId())) {
            log.info("Duplicate event ignored: eventId={}", event.getEventId());
            return;
        }

        NotificationType type;
        try {
            type = NotificationType.valueOf(event.getEventType());
        } catch (Exception e) {
            log.warn("Unknown event type: {}", event.getEventType());
            markProcessed(event);
            return;
        }

        ComplaintEventPayload payload = event.getPayload();
        UUID complainantId = payload.getComplainantUserId();

        // In-app notification for complainant
        var template = templateService.forEvent(type, payload);
        createAndOptionallyEmail(complainantId, payload, event.getEventId(), type, template, NotificationChannel.IN_APP);

        // Investigator notification on assignment
        if (type == NotificationType.COMPLAINT_ASSIGNED && payload.getAssignedInvestigatorId() != null) {
            var invTemplate = templateService.forInvestigator(payload);
            createAndOptionallyEmail(payload.getAssignedInvestigatorId(), payload, event.getEventId(),
                    type, invTemplate, NotificationChannel.IN_APP);
        }

        try {
            markProcessed(event);
        } catch (DataIntegrityViolationException e) {
            log.info("Concurrent duplicate event handled: eventId={}", event.getEventId());
        }
    }

    private void createAndOptionallyEmail(UUID userId, ComplaintEventPayload payload, UUID eventId,
                                          NotificationType type, NotificationTemplateService.Template template,
                                          NotificationChannel channel) {
        Notification n = Notification.builder()
                .userId(userId)
                .complaintId(payload.getComplaintId())
                .complaintNumber(payload.getComplaintNumber())
                .eventId(eventId)
                .title(template.title())
                .message(template.message())
                .notificationType(type)
                .channel(channel)
                .status(NotificationStatus.PENDING)
                .isRead(false)
                .build();
        n = notificationRepository.save(n);
        log.info("In-app notification created: id={}, userId={}, type={}", n.getId(), userId, type);

        // Email (best-effort)
        try {
            String email = resolveEmail(userId);
            if (email != null) {
                emailService.send(email, template.title(), template.message());
                n.setStatus(NotificationStatus.SENT);
                n.setSentAt(Instant.now());
                notificationRepository.save(n);
            } else {
                n.setStatus(NotificationStatus.SENT); // in-app only
                notificationRepository.save(n);
            }
        } catch (Exception e) {
            n.setStatus(NotificationStatus.FAILED);
            n.setFailureReason(e.getMessage() != null && e.getMessage().length() > 500
                    ? e.getMessage().substring(0, 500) : e.getMessage());
            notificationRepository.save(n);
            log.error("Email failed for notification {}: {}", n.getId(), e.getMessage());
        }
    }

    private String resolveEmail(UUID authUserId) {
        try {
            Map<String, Object> profile = userServiceClient.getProfileByAuthUserId(internalSecret, authUserId);
            if (profile != null && profile.get("email") != null) {
                return profile.get("email").toString();
            }
        } catch (Exception e) {
            log.warn("Could not resolve email for user {}: {}", authUserId, e.getMessage());
        }
        return null;
    }

    private void markProcessed(ComplaintEvent event) {
        processedEventRepository.save(ProcessedEvent.builder()
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(UUID userId, Boolean isRead,
                                                                 NotificationType type, UUID complaintId,
                                                                 int page, int size) {
        size = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> result = notificationRepository.findFiltered(userId, isRead, type, complaintId, pageable);
        return toPage(result);
    }

    @Transactional(readOnly = true)
    public NotificationResponse getById(UUID id, UUID userId) {
        Notification n = notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        return toResponse(n);
    }

    @Transactional
    public NotificationResponse markRead(UUID id, UUID userId) {
        Notification n = notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        n.setRead(true);
        n.setReadAt(Instant.now());
        n.setStatus(NotificationStatus.READ);
        return toResponse(notificationRepository.save(n));
    }

    @Transactional
    public int markAllRead(UUID userId) {
        return notificationRepository.markAllRead(userId, Instant.now());
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount(UUID userId) {
        return UnreadCountResponse.builder()
                .unreadCount(notificationRepository.countByUserIdAndIsReadFalse(userId))
                .build();
    }

    private PageResponse<NotificationResponse> toPage(Page<Notification> page) {
        return PageResponse.<NotificationResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .userId(n.getUserId())
                .complaintId(n.getComplaintId())
                .complaintNumber(n.getComplaintNumber())
                .title(n.getTitle())
                .message(n.getMessage())
                .notificationType(n.getNotificationType())
                .channel(n.getChannel())
                .status(n.getStatus())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .readAt(n.getReadAt())
                .sentAt(n.getSentAt())
                .build();
    }
}
