package com.banking.account.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MoneyRequest(

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
            message = "Amount must be positive")
    @Digits(integer = 17, fraction = 2)
    BigDecimal amount,

    @Size(max = 255)
    String description

) {}
