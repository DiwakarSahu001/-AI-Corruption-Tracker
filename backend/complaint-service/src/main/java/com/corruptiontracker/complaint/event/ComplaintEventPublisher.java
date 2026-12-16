package com.corruptiontracker.complaint.event;

import com.corruptiontracker.complaint.entity.Complaint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintEventPublisher {

    private final KafkaTemplate<String, ComplaintEvent> kafkaTemplate;

    @Value("${app.kafka.topics.complaint-events:complaint-events}")
    private String complaintEventsTopic;

    public void publish(ComplaintEventType type, Complaint complaint, String correlationId) {
        ComplaintEvent event = ComplaintEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(type.name())
                .eventVersion(1)
                .occurredAt(Instant.now())
                .source("COMPLAINT-SERVICE")
                .correlationId(correlationId != null ? correlationId : UUID.randomUUID().toString())
                .aggregateType("COMPLAINT")
                .aggregateId(complaint.getId())
                .payload(ComplaintEventPayload.builder()
                        .complaintId(complaint.getId())
                        .complaintNumber(complaint.getComplaintNumber())
                        .complainantUserId(complaint.getComplainantUserId())
                        .title(complaint.getTitle())
                        .category(complaint.getCategory())
                        .priority(complaint.getPriority())
                        .status(complaint.getStatus())
                        .assignedInvestigatorId(complaint.getAssignedInvestigatorId())
                        .build())
                .build();

        String key = complaint.getId().toString();

        log.info("Publishing event: eventId={}, eventType={}, aggregateId={}, correlationId={}",
                event.getEventId(), event.getEventType(), event.getAggregateId(), event.getCorrelationId());

        try {
            CompletableFuture<SendResult<String, ComplaintEvent>> future =
                    kafkaTemplate.send(complaintEventsTopic, key, event);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Kafka event publishing failed: eventId={}, eventType={}, aggregateId={}, error={}",
                            event.getEventId(), event.getEventType(), event.getAggregateId(), ex.getMessage());
                } else {
                    log.info("Kafka event published successfully: eventId={}, partition={}, offset={}",
                            event.getEventId(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("Failed to send Kafka event: eventId={}, error={}", event.getEventId(), e.getMessage());
        }
    }
}
