package com.banking.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionReference,
        String accountNumber,
        String counterpartyAccountNumber,
        String transactionType,
        String entryType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String currency,
        String status,
        String description,
        LocalDateTime transactionDate
) {}
