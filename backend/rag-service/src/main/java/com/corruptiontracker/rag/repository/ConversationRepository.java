package com.corruptiontracker.rag.repository;

import com.corruptiontracker.rag.entity.InvestigationConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<InvestigationConversation, UUID> {
    Page<InvestigationConversation> findByUserId(UUID userId, Pageable pageable);
    Optional<InvestigationConversation> findByIdAndUserId(UUID id, UUID userId);
}
