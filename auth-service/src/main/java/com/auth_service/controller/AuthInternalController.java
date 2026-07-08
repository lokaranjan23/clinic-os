package com.auth_service.controller;


import com.auth_service.requestDto.TokenRequestDto;
import com.auth_service.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/internal/auth")
@PreAuthorize("hasAuthority('ROLE_INTERNAL_SERVICE')")
public class AuthInternalController {

    private final AuthService authService;

    public AuthInternalController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/checkBlacklist")
    public ResponseEntity<Void> checkBlacklist(@RequestBody TokenRequestDto requestDto) {

        String token= requestDto.getToken();
        authService.checkBlacklist(token);
        return ResponseEntity.ok().build();
    }




}
