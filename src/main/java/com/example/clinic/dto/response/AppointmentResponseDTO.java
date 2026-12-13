package com.example.clinic.dto.response;

import java.time.LocalDateTime;

public record AppointmentResponseDTO(
        Long id,
        LocalDateTime startsAt,
        String reason,
        String status,
        Long doctorId,
        String doctorName,
        Long patientId,
        String patientName
) {}