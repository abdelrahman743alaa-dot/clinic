package com.clinic.web.dto;

import com.clinic.model.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentDto(
        Long id,
        Long doctorId,
        String doctorName,
        Long patientId,
        String patientName,
        LocalDateTime startsAt,
        String reason,
        AppointmentStatus status
) {
}
