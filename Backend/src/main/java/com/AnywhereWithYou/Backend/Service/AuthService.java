package com.AnywhereWithYou.Backend.Service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.AnywhereWithYou.Backend.DTO.AuthResponseDTO;
import com.AnywhereWithYou.Backend.Entity.User;

@Service
public class AuthService {

    private final UserService userDetailsService;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            RefreshTokenService refreshTokenService,
            UserService userDetailsService,
            AccessTokenService accessTokenService) {
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
        this.accessTokenService = accessTokenService;
    }

    public AuthResponseDTO issueTokens(User user) {
        return new AuthResponseDTO(
                accessTokenService.generateToken(user),
                refreshTokenService.create(user.getEmail()),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name());
    }

    public AuthResponseDTO refresh(String raw) {
        String email = refreshTokenService.validate(raw);
        User user = userDetailsService.findByEmail(email);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return issueTokens(user);
    }

    public void logout(String raw) {
        refreshTokenService.revoke(raw);
    }

    
}
