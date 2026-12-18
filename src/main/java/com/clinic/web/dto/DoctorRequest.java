package com.clinic.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoctorRequest(

        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,

        @NotBlank(message = "specialty is required")
        @Size(max = 60, message = "specialty must be at most 60 characters")
        String specialty,

        @Size(max = 10, message = "room must be at most 10 characters")
        String room
) {
}
