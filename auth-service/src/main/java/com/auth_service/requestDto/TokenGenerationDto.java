package com.auth_service.requestDto;

public class TokenGenerationDto {

    private Long id;
    private String email;
    private String role;

    public TokenGenerationDto(Long id, String email, String role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public Long getId() {
        return id;
    }

    public String getRole() {
        return role;
    }
}
