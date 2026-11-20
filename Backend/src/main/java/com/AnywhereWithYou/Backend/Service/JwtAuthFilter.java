package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import java.io.IOException;
import java.util.List;
import java.util.List;

@Component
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
    private final AccessTokenService accessTokenService;

    public JwtAuthFilter(AccessTokenService accessTokenService) {
        this.accessTokenService = accessTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Authorization: Bearer <accessToken>
        String header = request.getHeader("Authorization");

        if (header != null 
            && header.startsWith("Bearer ")
            && SecurityContextHolder.getContext().getAuthentication() == null
        ) {
            String token = header.substring("Bearer ".length()).trim();
            try {
                Claims claims = accessTokenService.validateToken(token);
                String subject = claims.getSubject();
                String role = claims.get("role", String.class);
                if (subject != null && role != null) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    subject,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (JwtException | IllegalArgumentException exception) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}