package com.banking.account.service;

import com.banking.account.client.CustomerClient;
import com.banking.account.dto.*;
import com.banking.account.entity.*;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.repository.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class MoneyService {

    private static final BigDecimal MAX_BALANCE =
            new BigDecimal("99999999999999999.99");

    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final CustomerClient customerClient;

    public MoneyService(
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerRepository,
            CustomerClient customerClient) {

        this.accountRepository = accountRepository;
        this.ledgerRepository = ledgerRepository;
        this.customerClient = customerClient;
    }

    @Transactional
    public MoneyResponse deposit(
            String token,
            String accountNumber,
            MoneyRequest request) {

        return process(token, accountNumber, request, true);
    }

    @Transactional
    public MoneyResponse withdraw(
            String token,
            String accountNumber,
            MoneyRequest request) {

        return process(token, accountNumber, request, false);
    }

    private MoneyResponse process(
            String token,
            String accountNumber,
            MoneyRequest request,
            boolean deposit) {

        Long customerId = getActiveCustomerId(token);

        Account account = accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() ->
                    new AccountNotFoundException(
                        "Account not found"));

        if (!account.getCustomerId().equals(customerId)) {
            throw new AccountNotFoundException(
                    "Account not found");
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Account is not active");
        }

        if (request.amount() == null ||
                request.amount().signum() <= 0 ||
                request.amount().scale() > 2 ||
                request.amount().compareTo(MAX_BALANCE) > 0) {

            throw new IllegalArgumentException(
                    "Invalid transaction amount");
        }

        BigDecimal amount = request.amount()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal before = account.getBalance();

        if (!deposit && before.compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient account balance");
        }

        BigDecimal after = deposit
                ? before.add(amount)
                : before.subtract(amount);

        if (after.compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException(
                    "Maximum account balance exceeded");
        }

        String reference = "TXN-" +
                UUID.randomUUID().toString();

        String transactionType = deposit
                ? "DEPOSIT" : "WITHDRAWAL";

        String entryType = deposit
                ? "CREDIT" : "DEBIT";

        String description = request.description();

        if (description == null || description.isBlank()) {
            description = deposit
                    ? "Money deposited"
                    : "Money withdrawn";
        }

        account.setBalance(after);
        accountRepository.saveAndFlush(account);

        LedgerEntry ledger = new LedgerEntry(
                account.getId(),
                reference,
                transactionType,
                entryType,
                amount,
                before,
                after,
                description
        );

        ledgerRepository.saveAndFlush(ledger);

        return new MoneyResponse(
                reference,
                accountNumber,
                transactionType,
                amount,
                before,
                after,
                account.getCurrency(),
                "SUCCESS",
                ledger.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> getLedger(
            String token, String accountNumber) {

        Long customerId = getActiveCustomerId(token);

        Account account = accountRepository
                .findByAccountNumberAndCustomerId(
                    accountNumber, customerId)
                .orElseThrow(() ->
                    new AccountNotFoundException(
                        "Account not found"));

        return ledgerRepository
                .findByAccountIdOrderByIdDesc(account.getId());
    }

    private Long getActiveCustomerId(String token) {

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
}
