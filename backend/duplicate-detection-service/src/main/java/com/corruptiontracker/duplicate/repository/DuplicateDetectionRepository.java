package com.corruptiontracker.duplicate.repository;

import com.corruptiontracker.duplicate.entity.DuplicateDetection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface DuplicateDetectionRepository extends JpaRepository<DuplicateDetection, UUID> {
    Optional<DuplicateDetection> findFirstByComplaintIdOrderByCreatedAtDesc(UUID complaintId);
}
