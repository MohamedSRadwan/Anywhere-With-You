package com.AnywhereWithYou.Backend.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import com.AnywhereWithYou.Backend.Entity.User;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
            "development-only-secret-key-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));

    public JwtService() {

    }

    /**
     * Generates a JWT token for the given user details.
     * @param ud the user details
     * @return the generated JWT token
     */
    public String generateToken(User ud) {
        var now = new Date() ;
        return Jwts.builder()
                .setSubject(ud.getEmail())
                .issuedAt(now)
                .claim("role", ud.getRole()) // make sure this line don't cause errors
                .expiration(new Date(now.getTime() + 24*60*60*100))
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
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token){
        return validateToken(token).getSubject() ;
    }
}