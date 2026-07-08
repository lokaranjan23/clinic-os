package com.payment_service.client;

import com.payment_service.config.FeignClientConfig;
import com.payment_service.requestDto.BookingConfirmationRequestDto;
import com.payment_service.response.ApiResponse;
import com.payment_service.responseDto.SlotConfirmOrReleaseResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "BOOKING-SERVICE", configuration = FeignClientConfig.class
,url="http://localhost:8083/api/v1/internal/booking")
public interface BookingClient {

    @PostMapping("/confirm")
    ApiResponse<SlotConfirmOrReleaseResponseDto>  confirmSlot(@RequestBody BookingConfirmationRequestDto requestDto);
}