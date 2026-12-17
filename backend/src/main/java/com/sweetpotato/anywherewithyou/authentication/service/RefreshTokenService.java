package com.sweetpotato.anywherewithyou.authentication.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
	private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

	private final RefreshTokenRepository refreshTokenRepository;
	private final UserService userService;
	private final RefreshTokenRevocationService revocationService;
	private final Duration refreshExpiration;

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
			UserService userService,
			RefreshTokenRevocationService revocationService,
			@Value("${awy.jwt.refresh-expiration:7d}") Duration refreshExpiration) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.userService = userService;
		this.revocationService = revocationService;
		this.refreshExpiration = refreshExpiration;
	}

	public String create(String email) {
		logger.debug("Creating refresh token");
		String raw = UUID.randomUUID().toString();
		User user = userService.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));

		RefreshToken token = RefreshToken.builder()
				.user(user)
				.tokenHash(hash(raw))
				.expiresAt(Instant.now().plus(refreshExpiration))
				.build();
		refreshTokenRepository.save(token);
		return raw;
	}

	@Transactional
	public String validate(String raw) {
		if (raw == null || raw.isBlank()) {
			throw unauthorized();
		}

		RefreshToken token = refreshTokenRepository.findByTokenHash(hash(raw))
				.orElseThrow(this::unauthorized);

		// Reuse detection: a revoked token means the token was already used.
		// Revoke the whole family in a separate transaction so the throw below
		// cannot roll the revocation back.
		if (token.isRevoked()) {
			logger.warn("SECURITY ALERT: refresh token reuse detected for user {}",
					token.getUser().getId());
			revocationService.revokeAllForUser(token.getUser().getId());
			throw unauthorized();
		}

		if (!token.getExpiresAt().isAfter(Instant.now())) {
			throw unauthorized();
		}

		// Rotate: mark the presented token as used.
		token.setRevokedAt(Instant.now());
		refreshTokenRepository.save(token);
		logger.debug("Refresh token rotated successfully");
		return token.getUser().getEmail();
	}

	@Transactional
	public void revoke(String raw) {
		if (raw == null || raw.isBlank()) {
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
