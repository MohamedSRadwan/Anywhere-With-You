package com.sweetpotato.anywherewithyou.authentication.repository;

import com.sweetpotato.anywherewithyou.authentication.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(UUID userId);

    @Modifying
    @Query("""
                UPDATE RefreshToken t
                SET t.revokedAt = :now
                WHERE t.tokenHash = :hash
                AND t.revokedAt IS NULL
                AND t.expiresAt > :now
            """)
    int consume(@Param("hash") String hash, @Param("now") Instant now);
}
