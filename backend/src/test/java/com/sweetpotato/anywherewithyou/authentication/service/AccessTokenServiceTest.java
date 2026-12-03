package com.sweetpotato.anywherewithyou.authentication.service;

import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccessTokenServiceTest {

    private final AccessTokenService jwtService = new AccessTokenService(
            "test-only-jwt-secret-at-least-32-characters");

    private static User user() {
        return new User(UUID.randomUUID(), "user@example.com", "test_user", "hashed-password",
                AuthenticationProvider.LOCAL,
                Role.USER, Status.ACTIVATED, null, null);
    }

    @Test
    void generateTokenAndValidateTokenPreserveUserClaims() {
        User user = user();

        String token = jwtService.generateToken(user);

        Claims claims = jwtService.validateToken(token);

        assertEquals(user.getId().toString(), claims.getSubject());
        assertEquals(Role.USER.toString(), claims.get("role", String.class));
    }

    @Test
    void validateTokenRejectsTamperedToken() {
        User user = user();
        String token = jwtService.generateToken(user);
        int tamperIndex = token.length() - 2;
        char replacement = token.charAt(tamperIndex) == 'a' ? 'b' : 'a';
        String tamperedToken = token.substring(0, tamperIndex)
                + replacement
                + token.substring(tamperIndex + 1);

        assertThrows(JwtException.class, () -> jwtService.validateToken(tamperedToken));
    }
}
