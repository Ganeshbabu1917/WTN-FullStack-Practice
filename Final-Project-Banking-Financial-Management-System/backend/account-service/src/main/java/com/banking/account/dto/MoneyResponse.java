package com.banking.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MoneyResponse(
        String transactionReference,
        String accountNumber,
        String transactionType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String currency,
        String status,
        LocalDateTime transactionDate
) {}
