package com.corruptiontracker.rag.repository;

import com.corruptiontracker.rag.entity.InvestigationMessageSource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MessageSourceRepository extends JpaRepository<InvestigationMessageSource, UUID> {
    List<InvestigationMessageSource> findByMessageId(UUID messageId);
}
