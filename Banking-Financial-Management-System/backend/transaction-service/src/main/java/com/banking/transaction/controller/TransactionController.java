package com.banking.transaction.controller;

import com.banking.transaction.dto.TransactionResponse;
import com.banking.transaction.service.TransactionService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public List<TransactionResponse> getMyTransactions(
            @AuthenticationPrincipal Jwt jwt) {

        return service.getMyTransactions(jwt.getTokenValue());
    }

    @GetMapping("/account/{accountNumber}")
    public List<TransactionResponse> getAccountTransactions(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber) {

        return service.getAccountTransactions(
            jwt.getTokenValue(), accountNumber);
    }

    @GetMapping("/reference/{reference}")
    public List<TransactionResponse> getByReference(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String reference) {

        return service.getByReference(
            jwt.getTokenValue(), reference);
    }

    @GetMapping("/type/{type}")
    public List<TransactionResponse> getByType(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String type) {

        return service.getByType(jwt.getTokenValue(), type);
    }

    @GetMapping("/date")
    public List<TransactionResponse> getByDate(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end) {

        return service.getByDate(
            jwt.getTokenValue(), start, end);
    }

    @GetMapping("/admin/all")
    public List<TransactionResponse> getAllTransactions() {

        return service.getAllTransactions();
    }
}
