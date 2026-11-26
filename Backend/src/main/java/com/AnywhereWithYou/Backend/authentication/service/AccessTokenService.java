package com.AnywhereWithYou.Backend.authentication.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.AnywhereWithYou.Backend.user.entity.User;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AccessTokenService {
    private static final Logger logger = LoggerFactory.getLogger(AccessTokenService.class);

    // TODO: This must come from environment configuration in production
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
            "development-only-secret-key-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));

    private static final long JWT_MINUTES = 15;

    public AccessTokenService() {

    }

    /**
     * Generates a JWT token for the given user details.
     * @param user the user details
     * @return the generated JWT token
     */
    public String generateToken(User user) {
        logger.debug("Generating access token for authenticated user");
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("role", user.getRole().name())
                .setIssuedAt(java.util.Date.from(Instant.now()))
                .setExpiration(java.util.Date.from(Instant.now().plus(JWT_MINUTES, ChronoUnit.MINUTES)))
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * Validates the given JWT token and returns the claims if valid.
     * @param token the JWT token to validate
     * @return the claims contained in the token if valid
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public Claims validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(SECRET_KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            logger.debug("Access token validation succeeded");
            return claims;
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException exception) {
            logger.warn(
                    "Access token validation failed: {}",
                    exception.getClass().getSimpleName());
            throw exception;
        }
    }

    public String extractEmail(String token){
        return validateToken(token).getSubject() ;
    }
}