package com.example.clinic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoctorRequestDTO(
        @NotBlank(message = "Doctor name is required")
        String name,

        @NotBlank(message = "Specialty is required")
        @Size(max = 60)
        String specialty,

        @Size(max = 10)
        String room
) {}