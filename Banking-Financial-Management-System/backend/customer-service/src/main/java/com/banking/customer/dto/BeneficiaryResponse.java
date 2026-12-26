package com.banking.customer.dto;

import java.time.LocalDateTime;

public record BeneficiaryResponse(
    Long id,
    Long customerId,
    String beneficiaryName,
    String accountNumber,
    String ifscCode,
    String nickname,
    LocalDateTime createdAt
) {}
