package com.doctor_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name="AUTH-SERVICE",contextId = "userClient",
        url="http://localhost:8087/api/v1/user")
public interface AuthClient {
    @GetMapping("/getEmail")
    public String getEmailByUserId(@RequestParam Long userId);
}
