package com.banking.account.service;

import com.banking.account.client.CustomerClient;
import com.banking.account.dto.*;
import com.banking.account.entity.*;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.repository.AccountRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerClient customerClient;

    private final SecureRandom random = new SecureRandom();

    public AccountService(
            AccountRepository accountRepository,
            CustomerClient customerClient) {

        this.accountRepository = accountRepository;
        this.customerClient = customerClient;
    }

    private CustomerResponse getActiveCustomer(String token) {

        CustomerResponse customer =
                customerClient.getMyProfile("Bearer " + token);

        if (customer == null || customer.id() == null) {
            throw new AccessDeniedException(
                    "Valid customer profile required");
        }

        if (!"ACTIVE".equals(customer.status())) {
            throw new AccessDeniedException(
                    "Customer profile is not active");
        }

        return customer;
    }

    @Transactional
    public AccountResponse createAccount(
            String token, CreateAccountRequest request) {

        CustomerResponse customer = getActiveCustomer(token);

        Account account = new Account();

        account.setCustomerId(customer.id());
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(request.accountType());
        account.setIfscCode("SIMU0000001");
        account.setBalance(new BigDecimal("0.00"));
        account.setCurrency("INR");
        account.setStatus(AccountStatus.ACTIVE);

        return mapToResponse(
                accountRepository.saveAndFlush(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(String token) {

        CustomerResponse customer = getActiveCustomer(token);

        return accountRepository
                .findByCustomerId(customer.id())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(
            String token, String accountNumber) {

        CustomerResponse customer = getActiveCustomer(token);

        Account account = findOwnedAccount(
                accountNumber, customer.id());

        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(
            String token, String accountNumber) {

        CustomerResponse customer = getActiveCustomer(token);

        Account account = findOwnedAccount(
                accountNumber, customer.id());

        return new BalanceResponse(
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency());
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public AccountResponse updateAccountStatus(
            String accountNumber, AccountStatus status) {

        Account account = accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found"));

        if (account.getStatus() == AccountStatus.CLOSED
                && status != AccountStatus.CLOSED) {

            throw new IllegalArgumentException(
                    "Closed accounts cannot be reopened");
        }

        if (status == AccountStatus.CLOSED
                && account.getBalance()
                    .compareTo(BigDecimal.ZERO) != 0) {

            throw new IllegalArgumentException(
                    "Account balance must be zero before closure");
        }

        account.setStatus(status);

        return mapToResponse(
                accountRepository.saveAndFlush(account));
    }

    private Account findOwnedAccount(
            String accountNumber, Long customerId) {

        return accountRepository
                .findByAccountNumberAndCustomerId(
                        accountNumber, customerId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found"));
    }

    private String generateAccountNumber() {

        for (int attempt = 0; attempt < 20; attempt++) {

            StringBuilder number = new StringBuilder("1001");

            for (int i = 0; i < 12; i++) {
                number.append(random.nextInt(10));
            }

            String accountNumber = number.toString();

            if (!accountRepository
                    .existsByAccountNumber(accountNumber)) {

                return accountNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate account number");
    }

    private AccountResponse mapToResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType().name(),
                account.getIfscCode(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus().name(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
