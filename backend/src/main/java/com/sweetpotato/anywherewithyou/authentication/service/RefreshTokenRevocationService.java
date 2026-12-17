package com.sweetpotato.anywherewithyou.authentication.service;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.authentication.repository.RefreshTokenRepository;

/**
 * Revokes refresh tokens in a transaction of their own.
 *
 * Reuse detection throws an exception, and that would roll back any
 * revocation performed inside the caller's transaction. 
 * This is to ensure that the revocation is committed before the caller rolls back.
 * Running the revocation with {@code REQUIRES_NEW} commits it before the caller rolls back.
 */
@Service
public class RefreshTokenRevocationService {
	private static final Logger logger =
			LoggerFactory.getLogger(RefreshTokenRevocationService.class);

	private final RefreshTokenRepository refreshTokenRepository;

	public RefreshTokenRevocationService(
			RefreshTokenRepository refreshTokenRepository) {
		this.refreshTokenRepository = refreshTokenRepository;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void revokeAllForUser(UUID userId) {
		refreshTokenRepository.findAllByUserIdAndRevokedAtIsNull(userId)
				.forEach(token -> token.setRevokedAt(Instant.now()));
		logger.warn("All refresh tokens revoked for user {} due to reuse detection",
				userId);
	}
}
