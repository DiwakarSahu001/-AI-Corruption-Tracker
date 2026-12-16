package com.corruptiontracker.duplicate.repository;

import com.corruptiontracker.duplicate.entity.DuplicateCandidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DuplicateCandidateRepository extends JpaRepository<DuplicateCandidate, UUID> {
    List<DuplicateCandidate> findByDetectionId(UUID detectionId);
    List<DuplicateCandidate> findBySourceComplaintId(UUID sourceComplaintId);
    Page<DuplicateCandidate> findByReviewStatus(String reviewStatus, Pageable pageable);
}
