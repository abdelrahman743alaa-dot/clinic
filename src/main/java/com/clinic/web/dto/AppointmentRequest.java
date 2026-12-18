package com.clinic.web.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(

        @NotNull(message = "doctorId is required")
        Long doctorId,

        @NotNull(message = "patientId is required")
        Long patientId,

        @NotNull(message = "startsAt is required")
        @Future(message = "startsAt must be in the future")
        LocalDateTime startsAt,

        @Size(max = 255, message = "reason must be at most 255 characters")
        String reason
) {
}
