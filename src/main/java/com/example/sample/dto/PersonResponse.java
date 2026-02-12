package com.example.sample.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Response payload representing a person")
public record PersonResponse(

        @Schema(description = "Person's unique identifier", example = "1")
        Long id,

        @Schema(description = "Person's first name", example = "John")
        String firstName,

        @Schema(description = "Person's last name", example = "Doe")
        String lastName,

        @Schema(description = "Person's email address", example = "john.doe@example.com")
        String email,

        @Schema(description = "Person's date of birth", example = "1990-05-15")
        LocalDate dateOfBirth,

        @Schema(description = "Person's phone number", example = "+1-555-123-4567")
        String phoneNumber,

        @Schema(description = "Person's address", example = "123 Main St, Springfield, IL 62701")
        String address,

        @Schema(description = "Timestamp when the record was created")
        LocalDateTime createdAt,

        @Schema(description = "Timestamp when the record was last updated")
        LocalDateTime updatedAt
) {
}
