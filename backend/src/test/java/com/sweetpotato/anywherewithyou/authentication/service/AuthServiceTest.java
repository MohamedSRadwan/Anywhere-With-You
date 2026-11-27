package com.sweetpotato.anywherewithyou.authentication.service;

import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import com.sweetpotato.anywherewithyou.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserService userService;

    @Mock
    private AccessTokenService accessTokenService;

    @Test
    void issueTokensCombinesAccessRefreshAndUserDetails() {
        User user = user("user@example.com", "user", Role.USER);
        when(accessTokenService.generateToken(user)).thenReturn("access-token");
        when(refreshTokenService.create(user.getEmail())).thenReturn("refresh-token");
        AuthService service = new AuthService(
                refreshTokenService, userService, accessTokenService);

        AuthResponseDTO response = service.issueTokens(user);

        assertEquals(new AuthResponseDTO(
                "access-token", "refresh-token", "user", "user@example.com", "USER"), response);
    }

    @Test
    void refreshRejectsTokenWhenOwnerNoLongerExists() {
        when(refreshTokenService.validate("refresh-token"))
                .thenReturn("missing@example.com");
        when(userService.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        AuthService service = new AuthService(refreshTokenService, userService,
                accessTokenService);

        assertThrows(ResponseStatusException.class,
                () -> service.refresh("refresh-token"));
    }

    @Test
    void logoutDelegatesTokenRevocation() {
        AuthService service = new AuthService(refreshTokenService, userService,
                accessTokenService);

        service.logout("refresh-token");

        verify(refreshTokenService).revoke("refresh-token");
    }

    private static User user(String email, String username, Role role) {
        return new User(null, email, username, "hashed-password",
                AuthenticationProvider.LOCAL, role, Status.ACTIVATED, null,
                null);
    }
}
