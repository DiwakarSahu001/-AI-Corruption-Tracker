package com.corruptiontracker.user.repository;

import com.corruptiontracker.user.entity.ProfileStatus;
import com.corruptiontracker.user.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    Optional<UserProfile> findByAuthUserId(UUID authUserId);
    boolean existsByAuthUserId(UUID authUserId);
    boolean existsByEmail(String email);

    @Query("""
        SELECT p FROM UserProfile p
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(p.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(p.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(p.email) LIKE LOWER(CONCAT('%', :search, '%')) OR
               LOWER(p.phone) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:status IS NULL OR p.status = :status)
        """)
    Page<UserProfile> search(@Param("search") String search,
                             @Param("status") ProfileStatus status,
                             Pageable pageable);
}
