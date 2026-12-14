package com.sweetpotato.anywherewithyou.authentication.service;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);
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
        String requestPath = request.getMethod() + " " + request.getRequestURI();

        if (header == null || header.isBlank()) {
            logger.debug("JWT authentication skipped for {}: Authorization header missing", requestPath);
        } else if (!header.startsWith("Bearer ")) {
            logger.warn("JWT authentication rejected for {}: Authorization scheme is not Bearer", requestPath);
        } else if (SecurityContextHolder.getContext().getAuthentication() != null) {
            logger.debug("JWT authentication skipped for {}: security context already authenticated", requestPath);
        } else {
            String token = header.substring("Bearer ".length()).trim();
            if (token.isEmpty()) {
                logger.warn("JWT authentication rejected for {}: Bearer token is empty", requestPath);
                filterChain.doFilter(request, response);
                return;
            }
            try {
                Claims claims = accessTokenService.validateToken(token);
                String subject = claims.getSubject();
                String role = claims.get("role", String.class);
                if (subject != null && role != null) {
                    UUID userId = UUID.fromString(subject); // validate uuid (for old stored tokens) can be remved later
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    subject,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    logger.debug("JWT authentication succeeded for {} with role {}", requestPath, role);
                } else {
                    logger.warn("JWT authentication rejected for {}: required claims are missing", requestPath);
                }
            } catch (JwtException | IllegalArgumentException exception) {
                logger.warn(
                        "JWT authentication rejected for {}: {}",
                        requestPath,
                        exception.getClass().getSimpleName());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
