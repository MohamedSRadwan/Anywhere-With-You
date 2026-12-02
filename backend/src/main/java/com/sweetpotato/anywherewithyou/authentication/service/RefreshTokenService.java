package com.sweetpotato.anywherewithyou.authentication.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.sweetpotato.anywherewithyou.authentication.model.RefreshToken;
import com.sweetpotato.anywherewithyou.authentication.repository.RefreshTokenRepository;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@Service
public class RefreshTokenService {
	// FIX: this should be configurable via application.properties or environment
	// variable
	private static final long REFRESH_TOKEN_DAYS = 7;
	private static final Logger logger =
			LoggerFactory.getLogger(RefreshTokenService.class);
	private final RefreshTokenRepository refreshTokenRepository;
	private final UserService userService;

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
			UserService userService) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.userService = userService;
	}

	public String create(String email) {
		logger.debug("Creating refresh token");
		String raw = UUID.randomUUID().toString();
		User user = userService.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));
		RefreshToken token = RefreshToken.builder().user(user).tokenHash(hash(raw))
				.expiresAt(Instant.now().plus(REFRESH_TOKEN_DAYS, ChronoUnit.DAYS))
				.build();
		refreshTokenRepository.save(token);
		return raw;
	}

	// TODO: This should use an atomic database update or pessimistic locking
	// Validates the token, marks it used (rotation), returns the owner's email.
	@Transactional
	public String validate(String raw) {
		if (raw == null || raw.isBlank()) {
			logger.warn("Refresh-token validation failed: token was empty");
			throw unauthorized();
		}

		RefreshToken token = refreshTokenRepository.findByTokenHash(hash(raw))
				.filter(t -> !t.isRevoked())
				.filter(t -> t.getExpiresAt().isAfter(Instant.now()))
				.orElseThrow(() -> {
					logger.warn(
							"Refresh-token validation failed: token was invalid, revoked, or expired");
					return unauthorized();
				});

		token.setRevokedAt(Instant.now());
		refreshTokenRepository.save(token);
		logger.debug("Refresh token rotated successfully");
		return token.getUser().getEmail();
	}

	@Transactional
	public void revoke(String raw) {
		if (raw == null || raw.isBlank()) {
			logger.warn("Refresh-token revocation skipped: token was empty");
			return;
		}
		refreshTokenRepository.findByTokenHash(hash(raw)).ifPresent(token -> {
			token.setRevokedAt(Instant.now());
			refreshTokenRepository.save(token);
			logger.debug("Refresh token revoked");
		});
	}

	private String hash(String raw) {
		return DigestUtils.sha256Hex(raw);
	}

	private ResponseStatusException unauthorized() {
		return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
	}

}
