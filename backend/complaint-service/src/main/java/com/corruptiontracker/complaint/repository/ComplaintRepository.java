package com.corruptiontracker.complaint.repository;

import com.corruptiontracker.complaint.entity.Complaint;
import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import com.corruptiontracker.complaint.enums.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    Page<Complaint> findByComplainantUserId(UUID complainantUserId, Pageable pageable);

    Optional<Complaint> findByIdAndComplainantUserId(UUID id, UUID complainantUserId);

    Page<Complaint> findByAssignedInvestigatorId(UUID investigatorId, Pageable pageable);

    @Query("""
        SELECT c FROM Complaint c
        WHERE (:status IS NULL OR c.status = :status)
          AND (:category IS NULL OR c.category = :category)
          AND (:priority IS NULL OR c.priority = :priority)
          AND (:search IS NULL OR :search = '' OR
               LOWER(c.complaintNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(c.location) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Complaint> search(@Param("status") ComplaintStatus status,
                           @Param("category") ComplaintCategory category,
                           @Param("priority") ComplaintPriority priority,
                           @Param("search") String search,
                           Pageable pageable);

    long countByComplaintNumberStartingWith(String prefix);
}
