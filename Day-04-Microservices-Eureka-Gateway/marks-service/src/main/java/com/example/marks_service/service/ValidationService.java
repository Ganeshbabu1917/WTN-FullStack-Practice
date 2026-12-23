
package com.example.marks_service.service;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.marks_service.client.StudentClient;
import com.example.marks_service.client.CourseClient;

import feign.FeignException;
import feign.RetryableException;

@Service
public class ValidationService {

    private final StudentClient studentClient;

    private final CourseClient courseClient;

    private final CircuitBreakerFactory<?, ?>
            circuitBreakerFactory;

    public ValidationService(
            StudentClient studentClient,
            CourseClient courseClient,
            CircuitBreakerFactory<?, ?>
                    circuitBreakerFactory) {

        this.studentClient = studentClient;
        this.courseClient = courseClient;
        this.circuitBreakerFactory =
                circuitBreakerFactory;
    }

    // Extract JWT from current authenticated request
    private String getAuthorizationHeader() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (!(authentication instanceof
                JwtAuthenticationToken jwtAuthentication)
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT authentication is required");
        }

        return "Bearer "
                + jwtAuthentication.getToken()
                        .getTokenValue();
    }

    // Validate Student
    public void validateStudent(int studentId) {

        String authorization =
                getAuthorizationHeader();

        boolean exists = circuitBreakerFactory
                .create("studentService")
                .run(() -> {

                    try {

                        executeWithRetry(() ->
                                studentClient.getStudentById(
                                        studentId,
                                        authorization));

                        return true;

                    } catch (FeignException.NotFound ex) {

                        return false;
                    }

                }, throwable -> {

                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Student Service validation failed");
                });

        if (!exists) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found with ID: "
                            + studentId);
        }
    }

    // Validate Course
    public void validateCourse(int courseId) {

        String authorization =
                getAuthorizationHeader();

        boolean exists = circuitBreakerFactory
                .create("courseService")
                .run(() -> {

                    try {

                        executeWithRetry(() ->
                                courseClient.getCourseById(
                                        courseId,
                                        authorization));

                        return true;

                    } catch (FeignException.NotFound ex) {

                        return false;
                    }

                }, throwable -> {

                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Course Service validation failed");
                });

        if (!exists) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found with ID: "
                            + courseId);
        }
    }

    // Retry transient failures
    private void executeWithRetry(Runnable operation) {

        for (int attempt = 1; attempt <= 3; attempt++) {

            try {

                operation.run();
                return;

            } catch (FeignException ex) {

                boolean retryable =
                        ex instanceof RetryableException
                        || ex.status() == 502
                        || ex.status() == 503
                        || ex.status() == 504;

                if (!retryable || attempt == 3) {

                    throw ex;
                }

                try {

                    Thread.sleep(500);

                } catch (InterruptedException interrupted) {

                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Retry interrupted",
                            interrupted);
                }
            }
        }
    }
}
