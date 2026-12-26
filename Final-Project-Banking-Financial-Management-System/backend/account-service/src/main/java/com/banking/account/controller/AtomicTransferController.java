package com.banking.account.controller;

import com.banking.account.dto.*;
import com.banking.account.service.AtomicTransferService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/accounts")
public class AtomicTransferController {

    private final AtomicTransferService service;
    private final String internalSecret;

    public AtomicTransferController(
        AtomicTransferService service,
        @Value("${banking.internal.secret}") String internalSecret
    ) {
        this.service = service;
        this.internalSecret = internalSecret;
    }

    @PostMapping("/transfer")
    public TransferResponse transfer(
        @AuthenticationPrincipal Jwt jwt,
        @RequestHeader(value = "X-Internal-Secret",
                       required = false) String supplied,
        @Valid @RequestBody TransferRequest request
    ) {
        if (supplied == null ||
            !MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8))) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Internal service access required");
        }

        return service.transfer(
            jwt.getTokenValue(), request);
    }
}
