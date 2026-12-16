package com.corruptiontracker.complaint.dto;

import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ComplaintCreateRequest {
    @NotBlank @Size(max = 300) private String title;
    @NotBlank @Size(max = 10000) private String description;
    @NotNull private ComplaintCategory category;
    @NotNull private ComplaintPriority priority;
    @NotBlank @Size(max = 300) private String location;
    @NotNull @PastOrPresent private LocalDate incidentDate;
}
