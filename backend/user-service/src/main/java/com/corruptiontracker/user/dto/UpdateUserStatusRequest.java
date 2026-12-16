package com.corruptiontracker.user.dto;

import com.corruptiontracker.user.entity.ProfileStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserStatusRequest {
    @NotNull private ProfileStatus status;
}
