package com.corruptiontracker.analytics.repository;

import com.corruptiontracker.analytics.entity.ProcessedAnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedAnalyticsEventRepository extends JpaRepository<ProcessedAnalyticsEvent, UUID> {
    boolean existsByEventId(UUID eventId);
}
