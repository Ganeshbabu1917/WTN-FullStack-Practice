package com.banking.customer.dto;

import jakarta.validation.constraints.*;

public record BeneficiaryRequest(

    @NotBlank(message = "Beneficiary name is required")
    @Size(max = 100)
    String beneficiaryName,

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^[0-9]{16}$",
             message = "Account number must contain 16 digits")
    String accountNumber,

    @NotBlank(message = "IFSC code is required")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$",
             message = "Invalid IFSC code")
    String ifscCode,

    @Size(max = 50)
    String nickname

) {}
