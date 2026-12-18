package com.example.clinic.web.dto;

public record DoctorDto(
        Long id,
        String name,
        String specialty,
        String room
) {
}
