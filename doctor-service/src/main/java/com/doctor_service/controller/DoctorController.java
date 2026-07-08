package com.doctor_service.controller;

import com.doctor_service.requestDto.*;
import com.doctor_service.response.ApiResponse;
import com.doctor_service.responseDto.*;
import com.doctor_service.security.JwtService;
import com.doctor_service.service.DoctorService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final JwtService jwtService;
    public DoctorController(DoctorService doctorService, JwtService jwtService) {
        this.doctorService=doctorService;
        this.jwtService=jwtService;
    }

    //http://localhost:8081/api/v1/doctor
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorCreationResponseDto>> createDoctor(@RequestBody DoctorCreationRequestDto doctorCreationRequestDto,
                                                                               HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);

        Long userId = jwtService.extractUserId(token);
        DoctorCreationResponseDto doctorResponse = doctorService.createDoctor(doctorCreationRequestDto, userId);
        ApiResponse<DoctorCreationResponseDto> response=new ApiResponse<>
                ("Doctor registered successfully",doctorResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //http://localhost:8081/api/v1/doctor/search
    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('ROLE_PATIENT')")
    public ResponseEntity<ApiResponse<List<DoctorSearchResponseDto>>> searchDoctors(
            @RequestParam Long stateId,
            @RequestParam Long cityId,
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) String specialization
    ) {
        List<DoctorSearchResponseDto> doctors = doctorService.searchDoctors(stateId, cityId,
                areaId, specialization);
        String message=doctors.isEmpty()
                ? "No doctors found"
                : "Doctors fetched successfully";
        ApiResponse<List<DoctorSearchResponseDto>> response=new ApiResponse<>(message,doctors);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    //http://localhost:8081/api/v1/doctor/1
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_PATIENT','ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<BookingServiceDoctorResponseDto>> getDoctorById(
            @PathVariable Long id
    ) {
        BookingServiceDoctorResponseDto responseDto = doctorService.getDoctorById(id);
        ApiResponse<BookingServiceDoctorResponseDto> response=new ApiResponse<>(
                "Doctor fetched successfully",
                responseDto
        );
        return ResponseEntity.ok(response);

    }


    //http://localhost:8081/api/v1/doctor/addSlots
    @PutMapping("/addSlots")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<AddSlotsResponseDto>> addSlots(
            @RequestBody AddSlotsRequestDto requestDto,HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId=jwtService.extractUserId(token);
        AddSlotsResponseDto addSlotsResponseDto = doctorService.addSlots(requestDto, userId);
        ApiResponse<AddSlotsResponseDto> response=new ApiResponse("Slots added successfully",addSlotsResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);

    }


    //http://localhost:8081/api/v1/doctor/me
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorProfileResponseDto>> getMyProfile(HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId=jwtService.extractUserId(token);
        DoctorProfileResponseDto doctor = doctorService.getProfile(userId);
        ApiResponse<DoctorProfileResponseDto> response=new ApiResponse<>(
                "Profile fetched successfully",
                doctor);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    //http://localhost:8081/api/v1/doctor/{id}/schedules
    @GetMapping("/{id}/schedules")
    @PreAuthorize("hasAnyAuthority('ROLE_PATIENT','ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<List<ResponseAppointmentScheduleDto>>> fetchScheduleByDoctorId(@PathVariable Long id){
        List<ResponseAppointmentScheduleDto> schedulesById = doctorService.getSchedulesById(id);

        String message=schedulesById.isEmpty()
                ?"No schedules available"
                :"Schedules fetched for doctor Id:" + id;

            ApiResponse<List<ResponseAppointmentScheduleDto>> response = new ApiResponse<>(message, schedulesById);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(response);
    }

    //http://localhost:8081/api/v1/doctor/update/{id}
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAuthority('ROLE_DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorUpdationResponseDto>> updateDoctor(
            @PathVariable Long id,
            @RequestBody DoctorUpdateRequestDto doctorDto, HttpServletRequest request) {
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId=jwtService.extractUserId(token);
        DoctorUpdationResponseDto doctor = doctorService.updateDoctor(id, doctorDto, userId);

        ApiResponse<DoctorUpdationResponseDto> response =
                new ApiResponse<>("Doctor updated successfully", doctor);

        return ResponseEntity.ok(response);
    }

}