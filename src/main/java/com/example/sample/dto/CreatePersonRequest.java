package com.example.sample.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Request payload for creating a new person")
public record CreatePersonRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        @Schema(description = "Person's first name", example = "John")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        @Schema(description = "Person's last name", example = "Doe")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        @Schema(description = "Person's email address", example = "john.doe@example.com")
        String email,

        @Past(message = "Date of birth must be in the past")
        @Schema(description = "Person's date of birth", example = "1990-05-15")
        LocalDate dateOfBirth,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        @Schema(description = "Person's phone number", example = "+1-555-123-4567")
        String phoneNumber,

        @Size(max = 500, message = "Address must not exceed 500 characters")
        @Schema(description = "Person's address", example = "123 Main St, Springfield, IL 62701")
        String address
) {
}
