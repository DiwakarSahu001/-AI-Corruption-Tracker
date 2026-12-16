package com.corruptiontracker.rag.repository;

import com.corruptiontracker.rag.entity.InvestigationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<InvestigationMessage, UUID> {
    List<InvestigationMessage> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);
}
