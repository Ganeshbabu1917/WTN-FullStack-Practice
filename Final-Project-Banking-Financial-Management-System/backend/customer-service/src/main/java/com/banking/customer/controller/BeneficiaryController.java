package com.banking.customer.controller;

import com.banking.customer.dto.*;
import com.banking.customer.service.BeneficiaryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService service;

    public BeneficiaryController(
            BeneficiaryService service) {

        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryResponse addBeneficiary(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BeneficiaryRequest request) {

        return service.addBeneficiary(
            Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping
    public List<BeneficiaryResponse> getMyBeneficiaries(
            @AuthenticationPrincipal Jwt jwt) {

        return service.getMyBeneficiaries(
            Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{id}")
    public BeneficiaryResponse getBeneficiary(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        return service.getBeneficiary(
            Long.valueOf(jwt.getSubject()), id);
    }

    @PutMapping("/{id}")
    public BeneficiaryResponse updateBeneficiary(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody BeneficiaryRequest request) {

        return service.updateBeneficiary(
            Long.valueOf(jwt.getSubject()), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBeneficiary(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        service.deleteBeneficiary(
            Long.valueOf(jwt.getSubject()), id);
    }
}
