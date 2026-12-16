package com.corruptiontracker.notification.dto;

import com.corruptiontracker.notification.enums.NotificationChannel;
import com.corruptiontracker.notification.enums.NotificationStatus;
import com.corruptiontracker.notification.enums.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class NotificationResponse {
    private UUID id;
    private UUID userId;
    private UUID complaintId;
    private String complaintNumber;
    private String title;
    private String message;
    private NotificationType notificationType;
    private NotificationChannel channel;
    private NotificationStatus status;
    private boolean isRead;
    private Instant createdAt;
    private Instant readAt;
    private Instant sentAt;
}
