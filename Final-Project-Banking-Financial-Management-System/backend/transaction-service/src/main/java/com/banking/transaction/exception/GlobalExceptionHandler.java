package com.banking.transaction.exception;

import feign.FeignException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status, String message) {

        return ResponseEntity.status(status).body(
            Map.of(
                "timestamp", LocalDateTime.now(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
            )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalid(
            IllegalArgumentException ex) {

        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleDenied(
            AccessDeniedException ex) {

        return error(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(
            FeignException ex) {

        return switch (ex.status()) {
            case 401 -> error(
                HttpStatus.UNAUTHORIZED, "Authentication failed");
            case 403 -> error(
                HttpStatus.FORBIDDEN, "Access denied");
            case 404 -> error(
                HttpStatus.NOT_FOUND, "Customer profile not found");
            default -> error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "CustomerService unavailable");
        };
    }
}
