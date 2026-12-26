package com.banking.transfer.dto;

public record BeneficiaryResponse(
    Long id,
    Long customerId,
    String beneficiaryName,
    String accountNumber,
    String ifscCode
) {}
