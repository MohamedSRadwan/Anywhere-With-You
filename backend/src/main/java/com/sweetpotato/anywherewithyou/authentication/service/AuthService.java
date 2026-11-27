package com.sweetpotato.anywherewithyou.authentication.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@Service
public class AuthService {
    private static final Logger logger =
            LoggerFactory.getLogger(AuthService.class);

    private final UserService userDetailsService;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(RefreshTokenService refreshTokenService,
            UserService userDetailsService,
            AccessTokenService accessTokenService) {
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
        this.accessTokenService = accessTokenService;
    }

    public AuthResponseDTO issueTokens(User user) {
        logger.debug("Issuing access and refresh tokens");
        return new AuthResponseDTO(accessTokenService.generateToken(user),
                refreshTokenService.create(user.getEmail()), user.getName(),
                user.getEmail(), user.getRole().name());
    }

    public AuthResponseDTO refresh(String raw) {
        logger.debug("Validating refresh token");
        String email = refreshTokenService.validate(raw);
        User user = userDetailsService.findByEmail(email).orElseThrow(() -> {
            logger.warn("Refresh rejected: token owner no longer exists");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        });
        logger.info("Refresh-token validation succeeded");
        return issueTokens(user);
    }

    public void logout(String raw) {
        logger.info("Revoking refresh token");
        refreshTokenService.revoke(raw);
    }
}
