package com.corruptiontracker.complaint.dto;

import com.corruptiontracker.complaint.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ComplaintStatusUpdateRequest {
    @NotNull private ComplaintStatus status;
}
