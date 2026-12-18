package com.example.clinic.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreatePatientRequest(

        @NotBlank(message = "Patient name is required")
        @Size(max = 255, message = "Patient name must be at most 255 characters")
        String name,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^01[0-9]{9}$", message = "Phone must be 11 digits and start with 01")
        String phone,

        @NotNull(message = "Birth date is required")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate
) {
}
