package com.booking_service.config;

import com.booking_service.security.JwtService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientConfig {

    private final JwtService jwtService;

    public FeignClientConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }
    @Bean
    public RequestInterceptor requestInterceptor(){
        return requestTemplate -> {
            String token = jwtService.generateInternalToken();
            requestTemplate.header("Authorization","Bearer "+token);
            System.out.println("token"+token);
        };
    }
}
