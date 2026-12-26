package com.banking.transfer.exception;

import feign.FeignException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(
        FeignException ex
    ) {
        int status = switch (ex.status()) {
            case 400, 401, 403, 404, 409 -> ex.status();
            default -> 503;
        };

        String message = switch (status) {
            case 400 -> "Transfer validation failed";
            case 401 -> "Authentication required";
            case 403 -> "Access denied";
            case 404 -> "Customer, account or beneficiary not found";
            case 409 -> "Transfer request conflict";
            default -> "Transfer outcome uncertain. Retry with the same idempotency key";
        };

        return ResponseEntity.status(status).body(
            Map.of("status", status, "message", message)
        );
    }
}
