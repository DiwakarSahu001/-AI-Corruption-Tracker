package com.corruptiontracker.notification.repository;

import com.corruptiontracker.notification.entity.Notification;
import com.corruptiontracker.notification.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByUserId(UUID userId, Pageable pageable);

    Optional<Notification> findByIdAndUserId(UUID id, UUID userId);

    long countByUserIdAndIsReadFalse(UUID userId);

    @Query("""
        SELECT n FROM Notification n
        WHERE n.userId = :userId
          AND (:isRead IS NULL OR n.isRead = :isRead)
          AND (:type IS NULL OR n.notificationType = :type)
          AND (:complaintId IS NULL OR n.complaintId = :complaintId)
        """)
    Page<Notification> findFiltered(@Param("userId") UUID userId,
                                    @Param("isRead") Boolean isRead,
                                    @Param("type") NotificationType type,
                                    @Param("complaintId") UUID complaintId,
                                    Pageable pageable);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now, n.status = 'READ' WHERE n.userId = :userId AND n.isRead = false")
    int markAllRead(@Param("userId") UUID userId, @Param("now") Instant now);
}
