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

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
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
	@Mock
	private RefreshTokenRevocationService revocationService;

	private RefreshTokenService service() {
		return new RefreshTokenService(refreshTokenRepository, userService,
				revocationService, Duration.ofDays(7));
	}

	private User user() {
		return new User(UUID.randomUUID(), "user@example.com", "user", null,
				AuthenticationProvider.LOCAL, UserRole.USER, UserStatus.ACTIVATED, null,
				null);
	}

	@Test
	void createStoresHashedTokenWithSevenDayExpiry() {
		RefreshTokenService service = service();
		User user = user();
		when(userService.findByEmail("user@example.com"))
				.thenReturn(Optional.of(user));
		Instant before = Instant.now().plusSeconds(7 * 24 * 60 * 60);

		String rawToken = service.create("user@example.com");

		ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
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
		when(refreshTokenRepository.consume(any(String.class), any(Instant.class)))
				.thenReturn(1);
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.of(stored));
		RefreshTokenService service = service();

		String owner = service.validate("raw-token");

		assertEquals("user@example.com", owner);
		verify(refreshTokenRepository).consume(any(String.class), any(Instant.class));
	}

	@Test
	void validateRejectsExpiredToken() {
		RefreshToken stored = new RefreshToken(null, user(), "hash", Instant.now(),
				Instant.now().minusSeconds(1), null);
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.of(stored));
		RefreshTokenService service = service();

		assertThrows(ResponseStatusException.class,
				() -> service.validate("raw-token"));
	}

	@Test
	void validateRejectsUnknownToken() {
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.empty());

		assertThrows(ResponseStatusException.class,
				() -> service().validate("unknown-token"));
	}

	@Test
	void reuseOfRevokedTokenRevokesWholeFamily() {
		User user = user();
		RefreshToken revoked = new RefreshToken(null, user, "hash", Instant.now(),
				Instant.now().plusSeconds(60), Instant.now().minusSeconds(1));
		when(refreshTokenRepository.findByTokenHash(any(String.class)))
				.thenReturn(Optional.of(revoked));

		assertThrows(ResponseStatusException.class,
				() -> service().validate("stolen-token"));

		verify(revocationService).revokeAllForUser(user.getId());
	}
}
