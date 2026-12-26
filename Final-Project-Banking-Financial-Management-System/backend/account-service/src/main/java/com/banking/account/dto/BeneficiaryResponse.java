package com.banking.account.dto;

public record BeneficiaryResponse(
    Long id,
    Long customerId,
    String beneficiaryName,
    String accountNumber,
    String ifscCode
) {}
