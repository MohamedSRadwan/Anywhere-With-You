package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.authentication.entity.RefreshToken;
import com.AnywhereWithYou.Backend.authentication.service.RefreshTokenService;
import com.AnywhereWithYou.Backend.authentication.repository.RefreshTokenRepository;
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

    @Test
    void createStoresHashedTokenWithSevenDayExpiry() {
        RefreshTokenService service = new RefreshTokenService(refreshTokenRepository);
        Instant before = Instant.now().plusSeconds(7 * 24 * 60 * 60);

        String rawToken = service.create("user@example.com");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken stored = captor.getValue();
        assertEquals(64, stored.getTokenHash().length());
        assertEquals("user@example.com", stored.getUserEmail());
        assertEquals(false, stored.isRevoked());
        assertEquals(true, stored.getExpiresAt().isAfter(before.minusSeconds(2)));
        assertEquals(true, stored.getExpiresAt().isBefore(before.plusSeconds(2)));
        assertEquals(false, stored.getTokenHash().equals(rawToken));
    }

    @Test
    void validateRotatesValidTokenAndReturnsOwner() {
        RefreshToken stored = new RefreshToken(
                null,
                "hash",
                "user@example.com",
                Instant.now().plusSeconds(60),
                false);
        when(refreshTokenRepository.findByTokenHash(any(String.class)))
                .thenReturn(Optional.of(stored));
        RefreshTokenService service = new RefreshTokenService(refreshTokenRepository);

        String owner = service.validate("raw-token");

        assertEquals("user@example.com", owner);
        assertEquals(true, stored.isRevoked());
        verify(refreshTokenRepository).save(stored);
    }

    @Test
    void validateRejectsExpiredToken() {
        RefreshToken stored = new RefreshToken(
                null,
                "hash",
                "user@example.com",
                Instant.now().minusSeconds(1),
                false);
        when(refreshTokenRepository.findByTokenHash(any(String.class)))
                .thenReturn(Optional.of(stored));
        RefreshTokenService service = new RefreshTokenService(refreshTokenRepository);

        assertThrows(ResponseStatusException.class, () -> service.validate("raw-token"));
    }
}
