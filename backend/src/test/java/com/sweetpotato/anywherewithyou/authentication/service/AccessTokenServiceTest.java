package com.sweetpotato.anywherewithyou.authentication.service;

import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccessTokenServiceTest {

	private final AccessTokenService jwtService =
			new AccessTokenService("test-only-jwt-secret-at-least-32-characters",
					Duration.ofMinutes(15));

    private static User user() {
		return new User(UUID.randomUUID(), "user@example.com", "test_user",
				"hashed-password", AuthenticationProvider.LOCAL, UserRole.USER,
				UserStatus.ACTIVATED, null, null);
    }

	@Test
	void generateTokenAndValidateTokenPreserveUserClaims() {
		User user = user();

		String token = jwtService.generateToken(user);

		Claims claims = jwtService.validateToken(token);

        assertEquals(user.getId().toString(), claims.getSubject());
		assertEquals(UserRole.USER.toString(), claims.get("role", String.class));
	}

	@Test
	void validateTokenRejectsTamperedToken() {
		User user = user();
		String token = jwtService.generateToken(user);
		int tamperIndex = token.length() - 2;
		char replacement = token.charAt(tamperIndex) == 'a' ? 'b' : 'a';
		String tamperedToken = token.substring(0, tamperIndex) + replacement
				+ token.substring(tamperIndex + 1);

		assertThrows(JwtException.class,
				() -> jwtService.validateToken(tamperedToken));
	}
}
