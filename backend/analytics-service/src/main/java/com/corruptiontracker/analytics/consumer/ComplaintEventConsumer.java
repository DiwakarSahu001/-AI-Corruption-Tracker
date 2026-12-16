package com.corruptiontracker.analytics.consumer;

import com.corruptiontracker.analytics.dto.ComplaintEvent;
import com.corruptiontracker.analytics.service.AnalyticsService;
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

    private final AnalyticsService analyticsService;

    @KafkaListener(
            topics = "${app.kafka.topics.complaint-events:complaint-events}",
            groupId = "analytics-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onEvent(@Payload ComplaintEvent event, Acknowledgment ack) {
        try {
            analyticsService.processEvent(event.getEventId(), event.getEventType(), event.getPayload());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Analytics event failed: {}", e.getMessage());
            throw e;
        }
    }
}
