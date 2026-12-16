package com.corruptiontracker.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class UpdateUserProfileRequest {
    @Size(max = 100) private String firstName;
    @Size(max = 100) private String lastName;
    @Size(max = 30)  private String phone;
    private LocalDate dateOfBirth;
    @Size(max = 500) private String address;
    @Size(max = 100) private String city;
    @Size(max = 100) private String state;
    @Size(max = 100) private String country;
    @Size(max = 20)  private String postalCode;
    @Size(max = 500) private String profileImageUrl;
}
