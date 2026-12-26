package com.banking.transfer.dto;

import java.math.BigDecimal;

public record TransferResponse(
    String transactionReference,
    String senderAccountNumber,
    String receiverAccountNumber,
    BigDecimal amount,
    BigDecimal senderBalance,
    BigDecimal receiverBalance,
    String currency,
    String status
) {}
