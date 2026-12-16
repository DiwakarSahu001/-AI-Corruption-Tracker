package com.corruptiontracker.notification.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class ComplaintEventPayload {
    private UUID complaintId;
    private String complaintNumber;
    private UUID complainantUserId;
    private String title;
    private String category;
    private String priority;
    private String status;
    private UUID assignedInvestigatorId;
}
