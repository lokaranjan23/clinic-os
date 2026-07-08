package com.auth_service.requestDto;


import com.auth_service.enums.Role;

public class RegisterUserDto {

    private String email;
    private String password;
    private Role role;

    public RegisterUserDto() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
