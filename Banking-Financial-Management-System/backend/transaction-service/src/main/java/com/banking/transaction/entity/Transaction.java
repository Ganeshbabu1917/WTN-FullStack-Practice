package com.banking.transaction.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(name = "transaction_reference", nullable = false, length = 50)
    private String transactionReference;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "counterparty_account_number", length = 20)
    private String counterpartyAccountNumber;

    @Column(name = "transaction_type", nullable = false, length = 20)
    private String transactionType;

    @Column(name = "entry_type", nullable = false, length = 10)
    private String entryType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_before", nullable = false,
            precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false,
            precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 255)
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Transaction() {}

    public Long getId() { return id; }
    public String getEventId() { return eventId; }

    public String getTransactionReference() {
        return transactionReference;
    }

    public Long getCustomerId() { return customerId; }
    public Long getAccountId() { return accountId; }
    public String getAccountNumber() { return accountNumber; }

    public String getCounterpartyAccountNumber() {
        return counterpartyAccountNumber;
    }

    public String getTransactionType() { return transactionType; }
    public String getEntryType() { return entryType; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceBefore() { return balanceBefore; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setEventId(String value) { eventId = value; }

    public void setTransactionReference(String value) {
        transactionReference = value;
    }

    public void setCustomerId(Long value) { customerId = value; }
    public void setAccountId(Long value) { accountId = value; }

    public void setAccountNumber(String value) {
        accountNumber = value;
    }

    public void setCounterpartyAccountNumber(String value) {
        counterpartyAccountNumber = value;
    }

    public void setTransactionType(String value) {
        transactionType = value;
    }

    public void setEntryType(String value) { entryType = value; }
    public void setAmount(BigDecimal value) { amount = value; }

    public void setBalanceBefore(BigDecimal value) {
        balanceBefore = value;
    }

    public void setBalanceAfter(BigDecimal value) {
        balanceAfter = value;
    }

    public void setCurrency(String value) { currency = value; }
    public void setStatus(String value) { status = value; }

    public void setDescription(String value) {
        description = value;
    }

    public void setTransactionDate(LocalDateTime value) {
        transactionDate = value;
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
