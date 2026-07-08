package com.payment_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret_key}")
    private String secretKey;

    public boolean validateToken(String token){
        try {
            JWT.require(Algorithm.HMAC256(secretKey))
                    .build()
                    .verify(token);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    public String generateInternalToken(){
        return JWT.create()
                .withSubject("PAYMENT-SERVICE")
                .withClaim("role", "ROLE_INTERNAL_SERVICE")
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis()+300000))
                .sign(Algorithm.HMAC256(secretKey));
    }

    public DecodedJWT decode(String token){
        return JWT.decode(token);
    }

    public String extractEmail(String token){
        return JWT.decode(token).getSubject();
    }

    public String extractRole(String token){
        return JWT.decode(token).getClaim("role").asString();
    }

    public Long extractUserId(String token){
        return JWT.decode(token).getClaim("userId").asLong();
    }
}
