

package com.example.auth_service.dto;

public record UserResponse(

        Long id,
        String name,
        String email,
        String role,
        Integer studentId

) {
}
