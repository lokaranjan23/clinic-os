package com.payment_service.config;

import com.payment_service.security.JwtService;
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
        };
    }
}
