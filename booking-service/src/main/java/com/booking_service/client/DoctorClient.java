package com.booking_service.client;

import com.booking_service.config.FeignClientConfig;
import com.booking_service.dto.Doctor;
import com.booking_service.requestDto.AppointmentAndSlotStatusReserveDto;
import com.booking_service.requestDto.AppointmentStatusConfirmOrReleaseDto;
import com.booking_service.response.ApiResponse;
import com.booking_service.responseDto.BookingServiceDoctorResponseDto;
import com.booking_service.responseDto.SlotConfirmOrReleaseResponseDto;
import com.booking_service.responseDto.SlotReservationResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="DOCTOR-SERVICE",configuration = FeignClientConfig.class,
        url="http://localhost:8081/api/v1/internal/doctor")
public interface DoctorClient {
    @GetMapping("/{id}")
    public BookingServiceDoctorResponseDto getDoctorById(
            @PathVariable Long id
    );

    @GetMapping("/booking/{userId}")
    public Doctor getByUserId(
            @PathVariable Long userId
    );

    @PutMapping("/reserve")
    public SlotReservationResponseDto reserveSlot(
            @RequestBody AppointmentAndSlotStatusReserveDto updateDto);

    @PutMapping("/confirm")
    public SlotConfirmOrReleaseResponseDto confirmSlot(
            @RequestBody AppointmentStatusConfirmOrReleaseDto updateDto);

    @PutMapping("/release")
    public ResponseEntity<ApiResponse<SlotConfirmOrReleaseResponseDto>> releaseSlot(
            @RequestBody AppointmentStatusConfirmOrReleaseDto updateDto);


}
