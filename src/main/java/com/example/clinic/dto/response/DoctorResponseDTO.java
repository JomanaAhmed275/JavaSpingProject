package com.example.clinic.dto.response;

public record DoctorResponseDTO(
        Long id,
        String name,
        String specialty,
        String room
) {}