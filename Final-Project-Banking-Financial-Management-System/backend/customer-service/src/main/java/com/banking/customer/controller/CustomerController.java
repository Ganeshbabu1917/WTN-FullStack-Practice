package com.banking.customer.controller;

import com.banking.customer.dto.*;
import com.banking.customer.entity.CustomerStatus;
import com.banking.customer.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCustomerRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());
        String email = jwt.getClaimAsString("email");

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(customerService.createCustomer(
                        userId, email, request
                ));
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                customerService.getMyProfile(userId)
        );
    }

    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateCustomerRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                customerService.updateMyProfile(userId, request)
        );
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers()
        );
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                customerService.getCustomerById(id)
        );
    }

    @PatchMapping("/admin/{id}/status")
    public ResponseEntity<CustomerResponse> updateCustomerStatus(
            @PathVariable Long id,
            @RequestParam CustomerStatus status) {

        return ResponseEntity.ok(
                customerService.updateCustomerStatus(id, status)
        );
    }
}
