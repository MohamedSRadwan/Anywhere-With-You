package com.AnywhereWithYou.Backend.Service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Service
public class JwtAuthFilter extends OncePerRequestFilter {
    /*
    Inherits from OncePerRequestFilter. 
    Intercepts every request, 
    reads the Authorization: Bearer <token> header from the request, 
    extracts the token and calls JwtService for validation. 
    Upon successful validation, it sets the user authentication information into SecurityContextHolder. 
    If there is no token or validation fails, it does nothing and lets the request continue through the filter chain 
    (whether it can ultimately be accessed is determined by SecurityConfig).
    */
    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(request, response);
    }
}