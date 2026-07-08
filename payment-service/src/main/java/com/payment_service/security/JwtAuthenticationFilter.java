package com.payment_service.security;

import com.payment_service.client.AuthBlacklistClient;
import com.payment_service.exception.UnauthorizedAccessException;
import com.payment_service.requestDto.TokenRequestDto;
import feign.Feign;
import feign.FeignException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final AuthBlacklistClient authBlacklistClient;
    private final JwtService jwtService;

    public JwtAuthenticationFilter(AuthBlacklistClient authBlacklistClient, JwtService jwtService) {
        this.authBlacklistClient = authBlacklistClient;
        this.jwtService = jwtService;
    }



    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader= request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }
        String token = authHeader.substring(7);
        TokenRequestDto tokenRequestDto= new TokenRequestDto();
        tokenRequestDto.setToken(token);
            try {
                authBlacklistClient.checkBlacklist(tokenRequestDto);
            } catch (FeignException.Unauthorized ex) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("""
                        {
                          "status":401,
                          "error":"UNAUTHORIZED_ACCESS_LOGIN_AGAIN",
                          "message":"User Already logged out"
                        }
                        """);

                return;
            }
        try {
            if (jwtService.validateToken(token)) {
                String subject= jwtService.decode(token).getSubject();
                String role = jwtService.extractRole(token);

                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        subject,
                        null,
                        Collections.singleton(new SimpleGrantedAuthority(role))
                );
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }catch (Exception e){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        filterChain.doFilter(request,response);
    }
}
