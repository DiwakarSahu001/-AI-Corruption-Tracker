package com.corruptiontracker.embedding.consumer;

import com.corruptiontracker.embedding.dto.ComplaintEvent;
import com.corruptiontracker.embedding.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintEventConsumer {

    private static final Set<String> RELEVANT = Set.of(
            "COMPLAINT_CREATED", "COMPLAINT_UPDATED"
    );

    private final EmbeddingService embeddingService;

    @KafkaListener(
            topics = "${app.kafka.topics.complaint-events:complaint-events}",
            groupId = "embedding-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onEvent(@Payload ComplaintEvent event, Acknowledgment ack) {
        if (event.getEventType() == null || !RELEVANT.contains(event.getEventType())) {
            ack.acknowledge();
            return;
        }
        log.info("Embedding event: eventId={}, type={}", event.getEventId(), event.getEventType());
        try {
            if (event.getPayload() != null) {
                embeddingService.generateFromEventPayload(event.getPayload());
            }
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Embedding processing failed eventId={}: {}", event.getEventId(), e.getMessage());
            throw e;
        }
    }
}
