package com.banking.transfer.client;

import com.banking.transfer.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "account-service")
public interface AccountClient {

    @PostMapping("/api/accounts/transfer")
    TransferResponse transfer(
        @RequestHeader("Authorization") String authorization,
        @RequestHeader("X-Internal-Secret") String internalSecret,
        @RequestBody TransferRequest request
    );
}
