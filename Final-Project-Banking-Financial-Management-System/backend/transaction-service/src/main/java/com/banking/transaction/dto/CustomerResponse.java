package com.banking.transaction.dto;

public record CustomerResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String status
) {}
