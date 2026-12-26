package com.banking.account.service;

import com.banking.account.client.*;
import com.banking.account.dto.*;
import com.banking.account.entity.*;
import com.banking.account.repository.*;
import com.banking.account.exception.AccountNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.List;

@Service
public class AtomicTransferService {

    private final AccountRepository accounts;
    private final TransferLedgerRepository ledger;
    private final CustomerClient customers;
    private final BeneficiaryClient beneficiaries;
    private final JdbcTemplate jdbc;

    public AtomicTransferService(
        AccountRepository accounts,
        TransferLedgerRepository ledger,
        CustomerClient customers,
        BeneficiaryClient beneficiaries,
        JdbcTemplate jdbc
    ) {
        this.accounts = accounts;
        this.ledger = ledger;
        this.customers = customers;
        this.beneficiaries = beneficiaries;
        this.jdbc = jdbc;
    }

    @Transactional
    public TransferResponse transfer(
        String token,
        TransferRequest request
    ) {
        String authorization = "Bearer " + token;

        CustomerResponse customer =
            customers.getMyProfile(authorization);

        if (!"ACTIVE".equals(customer.status())) {
            throw new AccessDeniedException(
                "Active customer required");
        }

        BeneficiaryResponse beneficiary =
            beneficiaries.getBeneficiary(
                request.beneficiaryId(), authorization);

        if (!customer.id().equals(
                beneficiary.customerId())) {
            throw new AccessDeniedException(
                "Invalid beneficiary");
        }

        String senderNumber =
            request.senderAccountNumber();

        String receiverNumber =
            beneficiary.accountNumber();

        if (senderNumber.equals(receiverNumber)) {
            throw new IllegalArgumentException(
                "Sender and receiver must be different");
        }

        BigDecimal amount = request.amount()
            .setScale(2, RoundingMode.UNNECESSARY);

        String reference = "TXN-" + UUID.nameUUIDFromBytes(
            ("TRANSFER:" + customer.id() + ":" +
                request.idempotencyKey())
                .getBytes(StandardCharsets.UTF_8)
        );

        String firstNumber =
            senderNumber.compareTo(receiverNumber) < 0
                ? senderNumber : receiverNumber;

        String secondNumber =
            firstNumber.equals(senderNumber)
                ? receiverNumber : senderNumber;

        Account first = accounts
            .findByAccountNumberForUpdate(firstNumber)
            .orElseThrow(() ->
                new AccountNotFoundException(
                    "Account not found"));

        Account second = accounts
            .findByAccountNumberForUpdate(secondNumber)
            .orElseThrow(() ->
                new AccountNotFoundException(
                    "Account not found"));

        Account sender = firstNumber.equals(senderNumber)
            ? first : second;

        Account receiver = firstNumber.equals(receiverNumber)
            ? first : second;

        if (!customer.id().equals(sender.getCustomerId())) {
            throw new AccessDeniedException(
                "Sender account does not belong to customer");
        }

        jdbc.queryForList(
            "SELECT id FROM ledger_entries WHERE transaction_reference = ? FOR UPDATE",
            reference
        );

        List<LedgerEntry> existing =
            ledger.findByTransactionReference(reference);

        if (!existing.isEmpty()) {

            LedgerEntry debit = existing.stream()
                .filter(e -> "DEBIT".equals(e.getEntryType()))
                .findFirst()
                .orElseThrow();

            LedgerEntry credit = existing.stream()
                .filter(e -> "CREDIT".equals(e.getEntryType()))
                .findFirst()
                .orElseThrow();

            if (!debit.getAccountId().equals(sender.getId())
                || !credit.getAccountId().equals(receiver.getId())
                || debit.getAmount().compareTo(amount) != 0) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Idempotency key already used");
            }

            return new TransferResponse(
                reference, senderNumber, receiverNumber,
                amount, debit.getBalanceAfter(),
                credit.getBalanceAfter(),
                sender.getCurrency(), "SUCCESS");
        }

        if (sender.getStatus() != AccountStatus.ACTIVE
            || receiver.getStatus() != AccountStatus.ACTIVE) {

            throw new IllegalArgumentException(
                "Both accounts must be active");
        }

        if (!receiver.getIfscCode().equals(
                beneficiary.ifscCode())) {

            throw new IllegalArgumentException(
                "Beneficiary IFSC does not match");
        }

        if (!sender.getCurrency().equals(
                receiver.getCurrency())) {

            throw new IllegalArgumentException(
                "Currency mismatch");
        }

        BigDecimal senderBefore = sender.getBalance();
        BigDecimal receiverBefore = receiver.getBalance();

        if (senderBefore.compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                "Insufficient balance");
        }

        BigDecimal senderAfter =
            senderBefore.subtract(amount);

        BigDecimal receiverAfter =
            receiverBefore.add(amount);

        if (receiverAfter.compareTo(
            new BigDecimal("99999999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                "Receiver balance limit exceeded");
        }

        String description =
            request.remarks() == null ||
            request.remarks().isBlank()
                ? "Internal fund transfer"
                : request.remarks().trim();

        sender.setBalance(senderAfter);
        receiver.setBalance(receiverAfter);

        accounts.save(sender);
        accounts.save(receiver);

        ledger.saveAndFlush(new LedgerEntry(
            sender.getId(), reference,
            "TRANSFER", "DEBIT", amount,
            senderBefore, senderAfter, description
        ));

        ledger.saveAndFlush(new LedgerEntry(
            receiver.getId(), reference,
            "TRANSFER", "CREDIT", amount,
            receiverBefore, receiverAfter, description
        ));

        jdbc.update("""
            INSERT INTO outbox_events
            (event_id, aggregate_id, event_type,
             payload, status, retry_count, created_at)
            VALUES (?, ?, 'FUND_TRANSFERRED',
                JSON_OBJECT(
                    'transactionReference', ?,
                    'senderAccountNumber', ?,
                    'receiverAccountNumber', ?,
                    'amount', ?
                ), 'PENDING', 0, NOW())
            """,
            reference.substring(4),
            reference,
            reference,
            senderNumber,
            receiverNumber,
            amount
        );

        return new TransferResponse(
            reference, senderNumber, receiverNumber,
            amount, senderAfter, receiverAfter,
            sender.getCurrency(), "SUCCESS");
    }
}

