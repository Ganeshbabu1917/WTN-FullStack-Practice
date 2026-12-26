package com.banking.account.controller;

import com.banking.account.dto.*;
import com.banking.account.entity.LedgerEntry;
import com.banking.account.service.MoneyService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class MoneyController {

    private final MoneyService moneyService;

    public MoneyController(MoneyService moneyService) {
        this.moneyService = moneyService;
    }

    @PostMapping("/{accountNumber}/deposit")
    public MoneyResponse deposit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber,
            @Valid @RequestBody MoneyRequest request) {

        return moneyService.deposit(
                jwt.getTokenValue(),
                accountNumber,
                request);
    }

    @PostMapping("/{accountNumber}/withdraw")
    public MoneyResponse withdraw(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber,
            @Valid @RequestBody MoneyRequest request) {

        return moneyService.withdraw(
                jwt.getTokenValue(),
                accountNumber,
                request);
    }

    @GetMapping("/{accountNumber}/ledger")
    public List<LedgerEntry> getLedger(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String accountNumber) {

        return moneyService.getLedger(
                jwt.getTokenValue(),
                accountNumber);
    }
}
