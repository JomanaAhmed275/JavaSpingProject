package com.example.clinic.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record PatientRequestDTO(
        @NotBlank(message = "Patient name is required")
        String name,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^01[0-9]{9}$",
                message = "Phone must be 11 digits and start with 01")
        String phone,

        @NotNull(message = "Birth date is required")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate
) {}