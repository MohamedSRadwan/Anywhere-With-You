package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void generateTokenAndValidateTokenPreserveUserClaims() {
        UserDetails user = new UserDetails(
                "user@example.com",
                "test_user",
                "hashed-password",
                RoleEnum.USER);

        String token = jwtService.generateToken(user);

        Claims claims = jwtService.validateToken(token);

        assertEquals(user.getUsername(), claims.getSubject());
        assertEquals(RoleEnum.USER.toString(), claims.get("role", String.class));
    }

    @Test
    void validateTokenRejectsTamperedToken() {
        UserDetails user = new UserDetails(
                "user@example.com",
                "test_user",
                "hashed-password",
                RoleEnum.USER);
        String token = jwtService.generateToken(user);
        String tamperedToken = token.substring(0, token.length() - 1) + "x";

        assertThrows(JwtException.class, () -> jwtService.validateToken(tamperedToken));
    }
}
