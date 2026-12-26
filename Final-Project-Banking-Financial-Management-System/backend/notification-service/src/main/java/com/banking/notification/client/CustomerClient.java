package com.banking.notification.client;

import com.banking.notification.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @GetMapping("/api/customers/me")
    CustomerResponse getMyProfile(
        @RequestHeader("Authorization") String authorization
    );
}
