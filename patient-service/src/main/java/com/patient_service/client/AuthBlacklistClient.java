package com.patient_service.client;

import com.patient_service.config.FeignClientConfig;
import com.patient_service.requestDto.TokenRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="AUTH-SERVICE",contextId = "authClient",configuration = FeignClientConfig.class,
        url="http://localhost:8087/api/v1/internal/auth")
public interface AuthBlacklistClient {

    @PostMapping("/checkBlacklist")
    public ResponseEntity<Void> checkBlacklist(@RequestBody TokenRequestDto requestDto);

}
