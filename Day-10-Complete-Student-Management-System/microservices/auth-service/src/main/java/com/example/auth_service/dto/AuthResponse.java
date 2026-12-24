
package com.example.auth_service.dto;

public record AuthResponse(

        String token,
        String tokenType,
        String name,
        String email,
        String role,
        Integer studentId

) {
}
