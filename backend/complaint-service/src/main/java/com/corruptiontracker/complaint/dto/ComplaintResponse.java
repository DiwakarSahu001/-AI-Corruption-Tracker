package com.corruptiontracker.complaint.dto;

import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import com.corruptiontracker.complaint.enums.ComplaintStatus;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder
public class ComplaintResponse {
    private UUID id;
    private String complaintNumber;
    private UUID complainantUserId;
    private String title;
    private String description;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private String location;
    private LocalDate incidentDate;
    private UUID assignedInvestigatorId;
    private Instant createdAt;
    private Instant updatedAt;
}
