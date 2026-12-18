package com.example.clinic.web.dto;

import java.time.LocalDateTime;

public record AppointmentDto(
        Long id,
        LocalDateTime startsAt,
        String reason,
        String status,
        Long doctorId,
        String doctorName,
        Long patientId,
        String patientName
) {
}
