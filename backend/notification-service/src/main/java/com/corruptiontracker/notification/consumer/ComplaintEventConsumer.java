package com.corruptiontracker.notification.consumer;

import com.corruptiontracker.notification.dto.ComplaintEvent;
import com.corruptiontracker.notification.service.NotificationService;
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

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "${app.kafka.topics.complaint-events:complaint-events}",
            groupId = "${spring.kafka.consumer.group-id:notification-service-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onComplaintEvent(@Payload ComplaintEvent event, Acknowledgment ack) {
        log.info("Received event: eventId={}, eventType={}, correlationId={}",
                event.getEventId(), event.getEventType(), event.getCorrelationId());
        try {
            notificationService.processComplaintEvent(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process event {}: {}", event.getEventId(), e.getMessage());
            // Do not acknowledge – will be retried / go to DLT based on config
            throw e;
        }
    }
}
