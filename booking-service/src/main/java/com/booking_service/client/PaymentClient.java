package com.booking_service.client;

import com.booking_service.config.FeignClientConfig;
import com.booking_service.requestDto.CreatePaymentRequestDto;
import com.booking_service.responseDto.PaymentResponseDto;
import com.booking_service.responseDto.PaymentStatusResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="PAYMENT-SERVICE", configuration = FeignClientConfig.class,
        url="http://localhost:8085/api/v1/payment")
public interface PaymentClient {


    @PostMapping("/create")
    public PaymentResponseDto createPayment(
            @RequestBody CreatePaymentRequestDto requestDto);

    @GetMapping("/status")
    public PaymentStatusResponseDto getStatus(Long bookingId);
}




