package org.iot.coursework.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.iot.coursework.validation.UkrainianPhoneNumber;

import java.time.LocalTime;
import java.util.Set;

@Data
public class RegisterDoctorRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String middleName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Phone number is required")
    @UkrainianPhoneNumber
    private String phoneNumber;

    // Password is optional for updates (can be null/empty to keep current password)
    private String password;

    private Integer experience;

    private LocalTime workingHoursStart;

    private LocalTime workingHoursEnd;

    private Set<Long> specializationIds;
}

