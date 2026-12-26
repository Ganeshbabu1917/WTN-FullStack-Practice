package com.banking.customer.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
    Long id,
    Long userId,
    String fullName,
    String email,
    String phone,
    String address,
    LocalDate dateOfBirth,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
