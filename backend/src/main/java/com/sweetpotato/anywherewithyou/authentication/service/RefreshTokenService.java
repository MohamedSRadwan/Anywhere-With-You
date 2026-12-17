package com.sweetpotato.anywherewithyou.authentication.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.sweetpotato.anywherewithyou.authentication.model.RefreshToken;
import com.sweetpotato.anywherewithyou.authentication.repository.RefreshTokenRepository;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RefreshTokenService {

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
		log.debug("Creating refresh token");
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
		if (raw == null || raw.isBlank())
			throw unauthorized();

		String hash = hash(raw);
		Instant now = Instant.now();

		if (refreshTokenRepository.consume(hash, now) == 1) {
			// I won the race: token was valid and is now consumed
			return refreshTokenRepository.findByTokenHash(hash)
					.orElseThrow(this::unauthorized)
					.getUser().getEmail();
		}

		// 0 rows updated: missing, expired, or already used
		RefreshToken token = refreshTokenRepository.findByTokenHash(hash)
				.orElseThrow(this::unauthorized);

		if (token.isRevoked()) {
			log.warn("SECURITY ALERT: refresh token reuse detected for user {}", token.getUser().getId());
			revocationService.revokeAllForUser(token.getUser().getId());
		}
		throw unauthorized();
	}

	@Transactional
	public void revoke(String raw) {
		if (raw == null || raw.isBlank()) {
			return;
		}
		refreshTokenRepository.findByTokenHash(hash(raw)).ifPresent(token -> {
			token.setRevokedAt(Instant.now());
			refreshTokenRepository.save(token);
			log.debug("Refresh token revoked");
		});
	}

	private String hash(String raw) {
		return DigestUtils.sha256Hex(raw);
	}

	private ResponseStatusException unauthorized() {
		return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
	}
}
