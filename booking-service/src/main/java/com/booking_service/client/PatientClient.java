package com.booking_service.client;

import com.booking_service.config.FeignClientConfig;
import com.booking_service.dto.Patient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "PATIENT-SERVICE", configuration = FeignClientConfig.class,
        url="http://localhost:8082/api/v1/internal/patient")
public interface PatientClient {
    @GetMapping("/{id}")
    public Patient getById(@PathVariable Long id);

    @GetMapping("/booking/{userId}")
    public Patient getByUserId(@PathVariable Long userId);
}

