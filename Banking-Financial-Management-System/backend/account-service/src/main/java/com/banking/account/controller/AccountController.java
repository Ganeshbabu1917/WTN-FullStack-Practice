package com.banking.account.controller;

import com.banking.account.dto.*;
import com.banking.account.entity.AccountStatus;
import com.banking.account.service.AccountService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAccountRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(
                        jwt.getTokenValue(), request));
    }

    @GetMapping("/me")
    public List<AccountResponse> getMyAccounts(
            @AuthenticationPrincipal Jwt jwt) {

        return accountService.getMyAccounts(
                jwt.getTokenValue());
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getAccount(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber) {

        return accountService.getAccount(
                jwt.getTokenValue(), accountNumber);
    }

    @GetMapping("/{accountNumber}/balance")
    public BalanceResponse getBalance(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber) {

        return accountService.getBalance(
                jwt.getTokenValue(), accountNumber);
    }

    @GetMapping("/admin/all")
    public List<AccountResponse> getAllAccounts() {

        return accountService.getAllAccounts();
    }

    @PatchMapping("/admin/{accountNumber}/status")
    public AccountResponse updateAccountStatus(
            @PathVariable String accountNumber,
            @RequestParam AccountStatus status) {

        return accountService.updateAccountStatus(
                accountNumber, status);
    }
}
