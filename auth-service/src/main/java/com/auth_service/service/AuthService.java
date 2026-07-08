package com.auth_service.service;


import com.auth_service.entity.BlacklistedToken;
import com.auth_service.exception.*;
import com.auth_service.repository.BlacklistedTokenRepository;
import com.auth_service.requestDto.LoginRequestDto;
import com.auth_service.requestDto.RegisterUserDto;
import com.auth_service.requestDto.TokenGenerationDto;
import com.auth_service.entity.User;
import com.auth_service.repository.UserRepository;
import com.auth_service.requestDto.UserPasswordUpdateDto;
import com.auth_service.responseDto.AuthResponse;
import com.auth_service.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final BlacklistedTokenRepository blacklistedTokenRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       BlacklistedTokenRepository blacklistedTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
    }




    public String register(RegisterUserDto dto) {

        if(userRepository.existsByEmail(dto.getEmail())) {
            throw new UserAlreadyExistsException("User already exists");
        }

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());

        userRepository.save(user);

        return "User Registered Successfully";
    }

    public AuthResponse login(LoginRequestDto dto){
        UsernamePasswordAuthenticationToken token=new UsernamePasswordAuthenticationToken(
                dto.getEmail(),dto.getPassword());
        Authentication authenticate = authenticationManager.authenticate(token);
        if(authenticate.isAuthenticated()){
            User user= userRepository.findByEmail(dto.getEmail()).orElseThrow(
                    ()-> new UserNotFoundException("User with email:"+dto.getEmail()+" not found")
            );
            TokenGenerationDto tokenDto=new TokenGenerationDto(user.getId(),user.getEmail(),
                    user.getRole().name());
            String jwtToken = jwtService.generateToken(tokenDto);
            AuthResponse response = new AuthResponse(jwtService.extractUserId(jwtToken),
                    jwtService.extractEmail(jwtToken),jwtService.extractRole(jwtToken),jwtToken);
            return response;
        }
        throw new RuntimeException("Authentication failed");
    }

    public String updatePassword(Long id, UserPasswordUpdateDto updateDto){
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found"));
        if(!passwordEncoder.matches(updateDto.getOldPassword(), user.getPassword())){
            throw new InvalidOldPasswordException("Enter valid old password");
        }

        if(passwordEncoder.matches(updateDto.getNewPassword(), user.getPassword())){
            throw new SameNewPasswordException("New password cannot be same as old password");
        }
        user.setPassword(passwordEncoder.encode(updateDto.getNewPassword()));
        userRepository.save(user);
        return "Password updated successfully";
    }

    public String logout(String token){
        try{if(!blacklistedTokenRepository.existsByToken(token)){
            BlacklistedToken blacklistedToken=new BlacklistedToken();
            blacklistedToken.setToken(token);
            blacklistedToken.setExpiresAt(jwtService.extractExpiration(token));
            blacklistedTokenRepository.save(blacklistedToken);
        }
        }catch(InvalidTokenException e){
            throw new InvalidTokenException("Invalid token");
        }

        return "LOGOUT_SUCCESSFUL";
    }

    public void checkBlacklist(String token){
        if(blacklistedTokenRepository.existsByToken(token)){
            throw new AlreadyLoggedOutException("User Already logged out");
        }
    }

}
