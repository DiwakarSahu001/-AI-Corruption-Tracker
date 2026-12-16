package com.corruptiontracker.user.dto;

import com.corruptiontracker.user.entity.ProfileStatus;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data @Builder
public class UserProfileResponse {
    private UUID id;
    private UUID authUserId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String profileImageUrl;
    private ProfileStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
