package com.banking.transfer.client;

import com.banking.transfer.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @GetMapping("/api/customers/me")
    CustomerResponse getMyProfile(
        @RequestHeader("Authorization") String authorization
    );

    @GetMapping("/api/beneficiaries/{id}")
    BeneficiaryResponse getBeneficiary(
        @PathVariable("id") Long id,
        @RequestHeader("Authorization") String authorization
    );
}
