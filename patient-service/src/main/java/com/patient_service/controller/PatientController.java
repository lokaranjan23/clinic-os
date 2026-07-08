package com.patient_service.controller;

import com.patient_service.repository.PatientRepository;
import com.patient_service.requestDto.PatientCreationRequestDto;
import com.patient_service.requestDto.PatientUpdateRequestDto;
import com.patient_service.response.ApiResponse;
import com.patient_service.responseDto.PatientCreationResponseDto;
import com.patient_service.responseDto.PatientProfileResponseDto;
import com.patient_service.responseDto.PatientUpdateResponseDto;
import com.patient_service.security.JwtService;
import com.patient_service.service.PatientService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@PreAuthorize("hasAuthority('ROLE_PATIENT')")
@RequestMapping("/api/v1/patient")
public class PatientController {

    private final PatientRepository patientRepository;
    private final PatientService patientService;
    private final JwtService jwtService;

    public PatientController(PatientRepository patientRepository, PatientService patientService, JwtService jwtService) {
        this.patientRepository = patientRepository;
        this.patientService = patientService;
        this.jwtService = jwtService;
    }

    //http://localhost:8082/api/v1/patient
    @PostMapping
    public ResponseEntity<ApiResponse<PatientCreationResponseDto>> createPatient(
            @RequestBody PatientCreationRequestDto requestDto,HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId= jwtService.extractUserId(token);
        PatientCreationResponseDto patient = patientService.createPatient(userId, requestDto);
        ApiResponse<PatientCreationResponseDto> response=new ApiResponse<>("Patient registered successfully", patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }



    //http://localhost:8082/api/v1/patient/me
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PatientProfileResponseDto>> getMyProfile(
            HttpServletRequest request) {
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId=jwtService.extractUserId(token);
        PatientProfileResponseDto patient = patientService.getMyProfile(userId);
        ApiResponse<PatientProfileResponseDto> response = new ApiResponse<>
                ("Details Fetched successfully",patient);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientUpdateResponseDto>> updatePatient(
            @PathVariable Long id,
            @RequestBody PatientUpdateRequestDto requestDto, HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId= jwtService.extractUserId(token);
        PatientUpdateResponseDto patient = patientService.updatePatient(id, userId, requestDto);
        ApiResponse<PatientUpdateResponseDto> response=new ApiResponse("Patient updated successfully", patient);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


}
