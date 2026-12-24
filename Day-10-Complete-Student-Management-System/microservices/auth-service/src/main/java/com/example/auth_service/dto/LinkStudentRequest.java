
package com.example.auth_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LinkStudentRequest(

        @NotNull(message = "Student ID is required")
        @Positive(message = "Student ID must be positive")
        Integer studentId

) {
}
