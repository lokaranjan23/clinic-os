package com.auth_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth_service.requestDto.TokenGenerationDto;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
@Service
public class JwtService {


    @Value("${jwt.secret-key}")
    private String secretKey;


    @Value("${jwt.expiration}")
    private long expiration;

    public String generateToken(TokenGenerationDto dto){
        return JWT.create()
                .withSubject(dto.getEmail())
                .withClaim("userId",dto.getId())
                .withClaim("role",dto.getRole())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis()+expiration))
                .sign(Algorithm.HMAC256(secretKey));
    }


    public boolean validateToken(String token){
        try {
            JWT.require(Algorithm.HMAC256(secretKey))
                    .build()
                    .verify(token)
                    .getSubject();
            return true;
        }catch (Exception e){
            return false;
        }
    }



// for fetching all objects details in token
    public DecodedJWT decode(String token) {
        return JWT.decode(token);
    }
// for fetching only required object details from token
    public String extractEmail(String token){
        return decode(token).getSubject();
    }

    public Long extractUserId(String token){
        return decode(token).getClaim("userId").asLong();
    }

    public String extractRole(String token){
        return decode(token).getClaim("role").asString();
    }

    public LocalDateTime extractExpiration(String token){
        Date date= decode(token).getExpiresAt();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
