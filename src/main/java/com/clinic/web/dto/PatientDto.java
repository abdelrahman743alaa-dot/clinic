package com.clinic.web.dto;

import java.time.LocalDate;

public record PatientDto(
        Long id,
        String name,
        String phone,
        LocalDate birthDate,
        int age
) {
}
