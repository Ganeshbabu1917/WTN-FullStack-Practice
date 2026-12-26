package com.banking.account.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(
    @NotBlank
    @Pattern(regexp = "^[0-9]{16}$")
    String senderAccountNumber,

    @NotNull
    @Positive
    Long beneficiaryId,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
    BigDecimal amount,

    @NotBlank
    @Size(max = 100)
    String idempotencyKey,

    @Size(max = 255)
    String remarks
) {}
