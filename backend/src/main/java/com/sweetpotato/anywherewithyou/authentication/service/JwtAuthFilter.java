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
import java.util.Optional;
import java.util.UUID;

import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository; // NEW IMPORT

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
    private final UserRepository userRepository;

    public JwtAuthFilter(AccessTokenService accessTokenService, UserRepository userRepository) {
        this.accessTokenService = accessTokenService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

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
            } else {
                try {
                    Claims claims = accessTokenService.validateToken(token);
                    String subject = claims.getSubject();
                    String role = claims.get("role", String.class);
                    
                    if (subject != null && role != null) {
                        UUID userId = UUID.fromString(subject);
                        
                        // Fetch the user to check their status and use them as the "Principal"
                        Optional<User> userOpt = userRepository.findById(userId);
                        
                        if (userOpt.isEmpty() || userOpt.get().getStatus() == UserStatus.DEACTIVATED) {
                            logger.warn("JWT authentication rejected for {}: user not found or deactivated", requestPath);
                            SecurityContextHolder.clearContext();
                        } else {
                            User user = userOpt.get();
                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(
                                            userId.toString(), // principal = user id (controllers use getName())
                                            null,
                                            List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                            logger.debug("JWT authentication succeeded for {} with role {}", requestPath, role);
                        }
                    } else {
                        logger.warn("JWT authentication rejected for {}: required claims are missing", requestPath);
                    }
                } catch (JwtException | IllegalArgumentException exception) {
                    logger.warn("JWT authentication rejected for {}: {}", requestPath, exception.getClass().getSimpleName());
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}