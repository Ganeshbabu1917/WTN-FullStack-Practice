package com.banking.transaction.service;

import com.banking.transaction.client.CustomerClient;
import com.banking.transaction.dto.*;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository repository;
    private final CustomerClient customerClient;

    public TransactionService(
            TransactionRepository repository,
            CustomerClient customerClient) {

        this.repository = repository;
        this.customerClient = customerClient;
    }

    public List<TransactionResponse> getMyTransactions(
            String token) {

        return repository
            .findByCustomerIdOrderByTransactionDateDesc(
                getCustomerId(token))
            .stream()
            .map(this::map)
            .toList();
    }

    public List<TransactionResponse> getAccountTransactions(
            String token, String accountNumber) {

        return repository
            .findByCustomerIdAndAccountNumberOrderByTransactionDateDesc(
                getCustomerId(token), accountNumber)
            .stream()
            .map(this::map)
            .toList();
    }

    public List<TransactionResponse> getByReference(
            String token, String reference) {

        return repository
            .findByCustomerIdAndTransactionReference(
                getCustomerId(token), reference)
            .stream()
            .map(this::map)
            .toList();
    }

    public List<TransactionResponse> getByType(
            String token, String type) {

        String normalized = type.toUpperCase(Locale.ROOT);

        if (!Set.of("DEPOSIT", "WITHDRAWAL", "TRANSFER")
                .contains(normalized)) {

            throw new IllegalArgumentException(
                "Invalid transaction type");
        }

        return repository
            .findByCustomerIdAndTransactionTypeOrderByTransactionDateDesc(
                getCustomerId(token), normalized)
            .stream()
            .map(this::map)
            .toList();
    }

    public List<TransactionResponse> getByDate(
            String token,
            LocalDateTime start,
            LocalDateTime end) {

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                "Start date must not be after end date");
        }

        return repository
            .findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                getCustomerId(token), start, end)
            .stream()
            .map(this::map)
            .toList();
    }

    public List<TransactionResponse> getAllTransactions() {

        return repository
            .findAllByOrderByTransactionDateDesc()
            .stream()
            .map(this::map)
            .toList();
    }

    private Long getCustomerId(String token) {

        CustomerResponse customer =
            customerClient.getMyProfile("Bearer " + token);

        if (customer == null ||
                customer.id() == null ||
                !"ACTIVE".equals(customer.status())) {

            throw new AccessDeniedException(
                "Active customer profile required");
        }

        return customer.id();
    }

    private TransactionResponse map(Transaction t) {

        return new TransactionResponse(
            t.getId(),
            t.getTransactionReference(),
            t.getAccountNumber(),
            t.getCounterpartyAccountNumber(),
            t.getTransactionType(),
            t.getEntryType(),
            t.getAmount(),
            t.getBalanceBefore(),
            t.getBalanceAfter(),
            t.getCurrency(),
            t.getStatus(),
            t.getDescription(),
            t.getTransactionDate()
        );
    }
}
