package com.example.clinic.dto.response;

import java.time.LocalDate;

public record PatientResponseDTO(
        Long id,
        String name,
        String phone,
        LocalDate birthDate,
        int age
) {}