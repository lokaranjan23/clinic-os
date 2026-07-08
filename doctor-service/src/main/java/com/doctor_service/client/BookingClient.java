package com.doctor_service.client;

import com.doctor_service.config.FeignClientConfig;
import com.doctor_service.requestDto.ReservationIdRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="BOOKING-SERVICE",configuration = FeignClientConfig.class,
        url="http://localhost:8083/api/v1/internal/booking")
public interface BookingClient {
    @PutMapping("/statusUpdate")
    public void statusUpdate(@RequestBody ReservationIdRequestDto requestDto);
}
