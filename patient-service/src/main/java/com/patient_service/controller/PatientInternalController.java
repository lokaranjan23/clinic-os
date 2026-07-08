package com.patient_service.controller;


import com.patient_service.response.ApiResponse;
import com.patient_service.responseDto.PatientBookingResponseDto;
import com.patient_service.responseDto.PatientProfileResponseDto;
import com.patient_service.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
@RequestMapping("/api/v1/internal/patient")
public class PatientInternalController {

    private PatientService patientService;

    public PatientInternalController(PatientService patientService) {
        this.patientService = patientService;
    }

    //http://localhost:8082/api/v1/patient?id=
    @GetMapping("/{id}")
    public PatientProfileResponseDto getById(
            @PathVariable Long id) {

        return patientService.getPatientById(id);
    }

    @GetMapping("/booking/{userId}")
    public PatientBookingResponseDto getByUserId(
            @PathVariable Long userId
    ){
        return patientService.getByUserId(userId);
    }
}
