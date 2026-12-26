package com.banking.account.client;

import com.banking.account.dto.BeneficiaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "customer-service",
    contextId = "beneficiaryClient"
)
public interface BeneficiaryClient {

    @GetMapping("/api/beneficiaries/{id}")
    BeneficiaryResponse getBeneficiary(
        @PathVariable("id") Long id,
        @RequestHeader("Authorization") String authorization
    );
}
