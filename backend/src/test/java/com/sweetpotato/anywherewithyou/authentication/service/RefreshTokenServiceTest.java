package com.sweetpotato.anywherewithyou.authentication.service;

import com.sweetpotato.anywherewithyou.authentication.model.RefreshToken;
import com.sweetpotato.anywherewithyou.authentication.repository.RefreshTokenRepository;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {
	@Mock
	private RefreshTokenRepository refreshTokenRepository;
	@Mock
	private UserService userService;

	private User user() {
		return new User(null, "user@example.com", "user", null,
				AuthenticationProvider.LOCAL, UserRole.USER, UserStatus.ACTIVATED, null,
				null);
	}

	@Test
	void createStoresHashedTokenWithSevenDayExpiry() {
		RefreshTokenService service =
				new RefreshTokenService(refreshTokenRepository, userService);
		User user = user();
		when(userService.findByEmail("user@example.com"))
				.thenReturn(Optional.of(user));
		Instant before = Instant.now().plusSeconds(7 * 24 * 60 * 60);

		String rawToken = service.create("user@example.com");

		ArgumentCaptor<RefreshToken> captor =
				ArgumentCaptor.forClass(RefreshToken.class);
		verify(refreshTokenRepository).save(captor.capture());
		RefreshToken stored = captor.getValue();
		assertEquals(64, stored.getTokenHash().length());
		assertEquals("user@example.com", stored.getUser().getEmail());
		assertEquals(false, stored.isRevoked());
		assertEquals(true, stored.getExpiresAt().isAfter(before.minusSeconds(2)));
		assertEquals(true, stored.getExpiresAt().isBefore(before.plusSeconds(2)));
		assertEquals(false, stored.getTokenHash().equals(rawToken));
	}

	@Test
	void validateRotatesValidTokenAndReturnsOwner() {
		RefreshToken stored = new RefreshToken(null, user(), "hash", Instant.now(),
				Instant.now().plusSeconds(60), null);
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.of(stored));
		RefreshTokenService service =
				new RefreshTokenService(refreshTokenRepository, userService);

		String owner = service.validate("raw-token");

		assertEquals("user@example.com", owner);
		assertEquals(true, stored.isRevoked());
		verify(refreshTokenRepository).save(stored);
	}

	@Test
	void validateRejectsExpiredToken() {
		RefreshToken stored = new RefreshToken(null, user(), "hash", Instant.now(),
				Instant.now().minusSeconds(1), null);
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.of(stored));
		RefreshTokenService service =
				new RefreshTokenService(refreshTokenRepository, userService);

		assertThrows(ResponseStatusException.class,
				() -> service.validate("raw-token"));
	}
}
