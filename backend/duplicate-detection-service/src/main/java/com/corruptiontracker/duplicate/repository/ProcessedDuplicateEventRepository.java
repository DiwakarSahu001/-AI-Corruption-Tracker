package com.corruptiontracker.duplicate.repository;

import com.corruptiontracker.duplicate.entity.ProcessedDuplicateEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedDuplicateEventRepository extends JpaRepository<ProcessedDuplicateEvent, UUID> {
    boolean existsByEventId(UUID eventId);
}
