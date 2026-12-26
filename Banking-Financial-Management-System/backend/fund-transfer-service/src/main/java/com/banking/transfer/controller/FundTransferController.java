package com.banking.transfer.controller;

import com.banking.transfer.dto.*;
import com.banking.transfer.service.FundTransferService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transfers")
public class FundTransferController {

    private final FundTransferService service;

    public FundTransferController(
        FundTransferService service
    ) {
        this.service = service;
    }

    @PostMapping
    public TransferResponse transfer(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody TransferRequest request
    ) {
        return service.transfer(
            jwt.getTokenValue(), request);
    }

    @GetMapping("/me")
    public List<Map<String, Object>> getMyTransfers(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.getMyTransfers(
            jwt.getTokenValue());
    }

    @GetMapping("/admin/all")
    public List<Map<String, Object>> getAllTransfers() {
        return service.getAllTransfers();
    }
}
