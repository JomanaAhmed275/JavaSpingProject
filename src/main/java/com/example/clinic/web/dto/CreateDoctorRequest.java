package com.example.clinic.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDoctorRequest(

        @NotBlank(message = "Doctor name is required")
        @Size(max = 255, message = "Doctor name must be at most 255 characters")
        String name,

        @NotBlank(message = "Specialty is required")
        @Size(max = 60, message = "Specialty must be at most 60 characters")
        String specialty,

        @Size(max = 10, message = "Room must be at most 10 characters")
        String room
) {
}
