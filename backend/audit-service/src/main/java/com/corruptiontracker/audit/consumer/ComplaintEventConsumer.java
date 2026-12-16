package com.corruptiontracker.audit.consumer;

import com.corruptiontracker.audit.dto.ComplaintEvent;
import com.corruptiontracker.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintEventConsumer {

    private final AuditService auditService;

    @KafkaListener(
            topics = "${app.kafka.topics.complaint-events:complaint-events}",
            groupId = "${spring.kafka.consumer.group-id:audit-service-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onComplaintEvent(@Payload ComplaintEvent event, Acknowledgment ack) {
        log.info("Audit received: eventId={}, eventType={}, correlationId={}",
                event.getEventId(), event.getEventType(), event.getCorrelationId());
        try {
            auditService.processComplaintEvent(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Audit processing failed eventId={}: {}", event.getEventId(), e.getMessage());
            throw e;
        }
    }
}
