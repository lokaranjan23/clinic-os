package com.auth_service.controller;

import com.auth_service.requestDto.LoginRequestDto;
import com.auth_service.requestDto.RegisterUserDto;
import com.auth_service.requestDto.UserPasswordUpdateDto;
import com.auth_service.response.ApiResponse;
import com.auth_service.responseDto.AuthResponse;
import com.auth_service.security.JwtService;
import com.auth_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {


    private final AuthService authService;
    private JwtService jwtService;


    public AuthController(AuthService authService, JwtService jwtService){
        this.authService=authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody RegisterUserDto registerUserDto){
        String registerResponse = authService.register(registerUserDto);
        ApiResponse<String> response=new ApiResponse<>("Registration Successful",registerResponse);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequestDto loginRequestDto){
        AuthResponse loginResponse = authService.login(loginRequestDto);
        ApiResponse<AuthResponse> response= new ApiResponse<>("Login successful",loginResponse);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/changePassword")
    public ResponseEntity<ApiResponse<String>> changePassword(@RequestBody UserPasswordUpdateDto updateDto,
                                                      HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        Long userId=jwtService.extractUserId(token);
        String authResponse = authService.updatePassword(userId, updateDto);
        ApiResponse<String> response=new ApiResponse("Password update successful",authResponse);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request){
        String authHeader=request.getHeader("Authorization");
        String token=authHeader.substring(7);
        String logoutResponse = authService.logout(token);
        ApiResponse<String> response=new ApiResponse<>("Logged out successfully",logoutResponse);
        return ResponseEntity.ok(response);

    }




}
