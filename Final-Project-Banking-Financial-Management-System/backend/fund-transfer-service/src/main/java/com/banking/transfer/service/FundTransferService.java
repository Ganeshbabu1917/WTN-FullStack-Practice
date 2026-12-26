package com.banking.transfer.service;

import com.banking.transfer.client.*;
import com.banking.transfer.dto.*;
import com.banking.transfer.repository.FundTransferRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Service
public class FundTransferService {

    private final FundTransferRepository repository;
    private final CustomerClient customers;
    private final AccountClient accounts;

    @org.springframework.beans.factory.annotation.Value("${banking.internal.secret}")
    private String internalSecret;

    public FundTransferService(
        FundTransferRepository repository,
        CustomerClient customers,
        AccountClient accounts
    ) {
        this.repository = repository;
        this.customers = customers;
        this.accounts = accounts;
    }

    public TransferResponse transfer(
        String token,
        TransferRequest request
    ) {
        String authorization = "Bearer " + token;

        CustomerResponse customer =
            getActiveCustomer(authorization);

        BeneficiaryResponse beneficiary =
            customers.getBeneficiary(
                request.beneficiaryId(), authorization);

        if (!customer.id().equals(
                beneficiary.customerId())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Invalid beneficiary");
        }

        String sender = request.senderAccountNumber();
        String receiver = beneficiary.accountNumber();

        if (sender.equals(receiver)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Sender and receiver must be different");
        }

        String reference = "TXN-" +
            UUID.nameUUIDFromBytes(
                ("TRANSFER:" + customer.id() + ":" +
                    request.idempotencyKey())
                    .getBytes(StandardCharsets.UTF_8)
            );

        repository.create(
            reference,
            request.idempotencyKey(),
            customer.id(),
            sender,
            receiver,
            request.amount(),
            request.remarks()
        );

        Map<String, Object> saved = repository.find(
            customer.id(), request.idempotencyKey());

        if (!reference.equals(
                saved.get("transaction_reference"))
            || !sender.equals(
                saved.get("sender_account_number"))
            || !receiver.equals(
                saved.get("receiver_account_number"))
            || ((BigDecimal) saved.get("amount"))
                .compareTo(request.amount()) != 0
            || !Objects.equals(
                saved.get("remarks"), request.remarks())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Idempotency key already used");
        }

        TransferResponse result =
            accounts.transfer(authorization, internalSecret, request);

        if (!reference.equals(
                result.transactionReference())
            || !sender.equals(
                result.senderAccountNumber())
            || !receiver.equals(
                result.receiverAccountNumber())
            || result.amount().compareTo(
                request.amount()) != 0
            || !"SUCCESS".equals(result.status())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Transfer response requires reconciliation");
        }

        repository.markSuccess(
            customer.id(), request.idempotencyKey());

        return result;
    }

    public List<Map<String, Object>> getMyTransfers(
        String token
    ) {
        CustomerResponse customer =
            getActiveCustomer("Bearer " + token);

        return repository.findByCustomer(customer.id());
    }

    public List<Map<String, Object>> getAllTransfers() {
        return repository.findAll();
    }

    private CustomerResponse getActiveCustomer(
        String authorization
    ) {
        CustomerResponse customer =
            customers.getMyProfile(authorization);

        if (customer.id() == null ||
            !"ACTIVE".equals(customer.status())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Active customer profile required");
        }

        return customer;
    }
}

