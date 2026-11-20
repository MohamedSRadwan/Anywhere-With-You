package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private final AccessTokenService jwtService = new AccessTokenService();

    private static User user() {
        return new User(null, "user@example.com", "test_user", "hashed-password",
                AuthenticationProvider.LOCAL, Language.ENGLISH, Role.USER,
                Status.ACTIVATED, null, null);
    }

    @Test
    void generateTokenAndValidateTokenPreserveUserClaims() {
        User user = user();

        String token = jwtService.generateToken(user);

        Claims claims = jwtService.validateToken(token);

        assertEquals(user.getEmail(), claims.getSubject());
        assertEquals(Role.USER.toString(), claims.get("role", String.class));
    }

    @Test
    void validateTokenRejectsTamperedToken() {
        User user = user();
        String token = jwtService.generateToken(user);
        String tamperedToken = token.substring(0, token.length() - 1) + "x";

        assertThrows(JwtException.class, () -> jwtService.validateToken(tamperedToken));
    }
}
