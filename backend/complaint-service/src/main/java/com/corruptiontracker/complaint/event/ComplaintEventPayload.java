package com.corruptiontracker.complaint.event;

import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import com.corruptiontracker.complaint.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ComplaintEventPayload {
    private UUID complaintId;
    private String complaintNumber;
    private UUID complainantUserId;
    private String title;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private UUID assignedInvestigatorId;
}
