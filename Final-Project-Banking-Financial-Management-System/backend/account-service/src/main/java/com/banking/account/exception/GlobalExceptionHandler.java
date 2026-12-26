package com.banking.account.exception;

import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> error(
            HttpStatus status, String message) {

        return ResponseEntity.status(status).body(
                new ErrorResponse(
                    LocalDateTime.now(),
                    status.value(),
                    status.getReasonPhrase(),
                    message
                )
        );
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(
            AccountNotFoundException ex) {

        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> forbidden(
            AccessDeniedException ex) {

        return error(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> badRequest(
            IllegalArgumentException ex) {

        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation failed");

        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> conflict(
            DataIntegrityViolationException ex) {

        return error(HttpStatus.CONFLICT,
                "Account data conflict. Please retry.");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> customerServiceError(
            FeignException ex) {

        if (ex.status() == 404) {
            return error(HttpStatus.NOT_FOUND,
                    "Customer profile not found");
        }

        if (ex.status() == 401) {
            return error(HttpStatus.UNAUTHORIZED,
                    "Customer authentication failed");
        }

        if (ex.status() == 403) {
            return error(HttpStatus.FORBIDDEN,
                    "Customer access denied");
        }

        return error(HttpStatus.SERVICE_UNAVAILABLE,
                "Customer service is unavailable");
    }
}
