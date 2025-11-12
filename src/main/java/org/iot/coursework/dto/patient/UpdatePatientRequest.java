package org.iot.coursework.dto.patient;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO for updating patient information (password is optional)
 */
@Data
public class UpdatePatientRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String middleName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    private String password; // Optional - only update if provided

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth; // Optional - only update if provided

    private String address;
}

