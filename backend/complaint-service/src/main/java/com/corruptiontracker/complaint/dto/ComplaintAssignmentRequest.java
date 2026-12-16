package com.corruptiontracker.complaint.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.UUID;

@Data
public class ComplaintAssignmentRequest {
    @NotNull private UUID investigatorId;
}
