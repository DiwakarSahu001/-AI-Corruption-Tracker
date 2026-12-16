package com.corruptiontracker.complaint.dto;

import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ComplaintUpdateRequest {
    @Size(max = 300) private String title;
    @Size(max = 10000) private String description;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    @Size(max = 300) private String location;
    private LocalDate incidentDate;
}
