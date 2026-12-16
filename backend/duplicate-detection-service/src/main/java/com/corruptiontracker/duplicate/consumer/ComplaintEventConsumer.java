package com.corruptiontracker.duplicate.consumer;

import com.corruptiontracker.duplicate.dto.ComplaintEvent;
import com.corruptiontracker.duplicate.service.DuplicateDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintEventConsumer {

    private static final Set<String> RELEVANT = Set.of("COMPLAINT_CREATED", "COMPLAINT_UPDATED");

    private final DuplicateDetectionService detectionService;

    @Value("${app.duplicate.system-auth-header:}")
    private String systemAuthHeader;

    @KafkaListener(
            topics = "${app.kafka.topics.complaint-events:complaint-events}",
            groupId = "duplicate-detection-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onEvent(@Payload ComplaintEvent event, Acknowledgment ack) {
        if (event.getEventType() == null || !RELEVANT.contains(event.getEventType())) {
            ack.acknowledge();
            return;
        }
        try {
            UUID complaintId = event.getAggregateId();
            if (complaintId == null && event.getPayload() != null && event.getPayload().get("complaintId") != null) {
                complaintId = UUID.fromString(event.getPayload().get("complaintId").toString());
            }
            if (complaintId == null) {
                ack.acknowledge();
                return;
            }
            // Use empty/system header for internal async path; APIs use real JWT
            String auth = systemAuthHeader != null && !systemAuthHeader.isBlank()
                    ? systemAuthHeader : "Bearer system";
            detectionService.processEvent(event.getEventId(), complaintId, event.getPayload(), auth);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Duplicate detection consumer failed: {}", e.getMessage());
            throw e;
        }
    }
}
