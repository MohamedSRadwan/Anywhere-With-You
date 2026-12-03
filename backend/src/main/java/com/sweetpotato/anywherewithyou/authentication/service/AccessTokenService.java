package com.sweetpotato.anywherewithyou.authentication.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class AccessTokenService {
    private static final Logger logger =
            LoggerFactory.getLogger(AccessTokenService.class);

    private final SecretKey secretKey;

    private static final long JWT_MINUTES = 15;

    public AccessTokenService(@Value("${awy.jwt.secret}") String jwtSecret) {
        this.secretKey =
                Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a JWT token for the given user details.
     * 
     * @param user the user details
     * @return the generated JWT token
     */
    public String generateToken(User user) {
        logger.debug("Generating access token for authenticated user");
        return Jwts.builder()
                .claim("role", user.getRole().name())
                .subject(user.getId().toString())
                .issuedAt(java.util.Date.from(Instant.now()))
                .expiration(java.util.Date.from(
                        Instant.now().plus(JWT_MINUTES, ChronoUnit.MINUTES)))
                .signWith(secretKey).compact();
    }

    /**
     * Validates the given JWT token and returns the claims if valid.
     * 
     * @param token the JWT token to validate
     * @return the claims contained in the token if valid
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public Claims validateToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token).getPayload();
            logger.debug("Access token validation succeeded");
            return claims;
        } catch (io.jsonwebtoken.JwtException
                | IllegalArgumentException exception) {
            logger.warn("Access token validation failed: {}",
                    exception.getClass().getSimpleName());
            throw exception;
        }
    }

    public String extractUserId(String token) {
        return validateToken(token).getSubject();
    }
}
