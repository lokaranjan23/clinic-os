package com.doctor_service.controller;

import com.doctor_service.requestDto.AppointmentAndSlotStatusReserveDto;
import com.doctor_service.requestDto.AppointmentStatusConfirmOrReleaseDto;
import com.doctor_service.responseDto.BookingServiceDoctorResponseDto;
import com.doctor_service.responseDto.SlotConfirmOrReleaseResponseDto;
import com.doctor_service.responseDto.SlotReservationResponseDto;
import com.doctor_service.service.DoctorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/internal/doctor")
@PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
public class DoctorInternalController {

    private final DoctorService doctorService;

    public DoctorInternalController(
            DoctorService doctorService
    ) {
        this.doctorService = doctorService;
    }

    //http://localhost:8081/api/v1/internal/doctor/booking/{userId}
    @GetMapping("/booking/{userId}")
    public BookingServiceDoctorResponseDto getByUserId(
            @PathVariable Long userId
    ) {
        return doctorService.getByUserId(userId);
    }

    //http://localhost:8081/api/v1/internal/doctor/1
    @GetMapping("/{id}")
    public BookingServiceDoctorResponseDto getDoctorById(
            @PathVariable Long id
    ) {
        return doctorService.getDoctorById(id);
    }

    //http://localhost:8081/api/v1/internal/doctor/reserve
    @PutMapping("/reserve")
    public SlotReservationResponseDto reserveSlot(
            @RequestBody AppointmentAndSlotStatusReserveDto dto
    ) {
        return doctorService.reserveSlot(dto);
    }

    //http://localhost:8081/api/v1/internal/doctor/confirm
    @PutMapping("/confirm")
    public SlotConfirmOrReleaseResponseDto confirmSlot(
            @RequestBody AppointmentStatusConfirmOrReleaseDto dto
    ) {
        return doctorService.confirmSlot(dto);
    }

    //http://localhost:8081/api/v1/internal/doctor/release
    @PutMapping("/release")
    public SlotConfirmOrReleaseResponseDto releaseSlot(
            @RequestBody AppointmentStatusConfirmOrReleaseDto dto
    ) {
        return doctorService.releaseSlot(dto);
    }
}