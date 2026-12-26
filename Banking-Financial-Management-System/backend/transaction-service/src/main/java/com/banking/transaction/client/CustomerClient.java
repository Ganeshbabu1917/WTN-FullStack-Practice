package com.banking.transaction.client;

import com.banking.transaction.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @GetMapping("/api/customers/me")
    CustomerResponse getMyProfile(
        @RequestHeader("Authorization") String authorization);
}
