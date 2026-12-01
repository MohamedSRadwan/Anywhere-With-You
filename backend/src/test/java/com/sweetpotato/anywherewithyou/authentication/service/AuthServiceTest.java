package com.sweetpotato.anywherewithyou.authentication.service;

import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import com.sweetpotato.anywherewithyou.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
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

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService service() {
        return new AuthService(refreshTokenService, userService,
                accessTokenService, passwordEncoder, "google-client-id");
    }

    @Test
    void signInRejectsMissingBody() {
        ResponseEntity<?> response = service().handleSignIn(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("error", "Email and password are required"),
                response.getBody());
    }

    @Test
    void signInRejectsMissingEmailOrPassword() {
        AuthService authService = service();

        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignIn(new SignInDTO(null, "password"))
                        .getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignIn(new SignInDTO("user@example.com", null))
                        .getStatusCode());
    }

    @Test
    void signInRejectsUnknownEmail() {
        SignInDTO request = new SignInDTO("missing@example.com", "password");
        when(userService.findByEmail(request.getEmail()))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = service().handleSignIn(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid credentials"), response.getBody());
    }

    @Test
    void signInRejectsIncorrectPassword() {
        SignInDTO request = new SignInDTO("user@example.com", "wrong-password");
        User user = user(request.getEmail(), "user", "hashed-password", Role.USER);
        when(userService.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(),
                user.getHashedPassword())).thenReturn(false);

        ResponseEntity<?> response = service().handleSignIn(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid credentials"), response.getBody());
    }

    @Test
    void signInReturnsTokensForValidCredentials() {
        SignInDTO request = new SignInDTO("user@example.com", "password");
        User user = user(request.getEmail(), "user", "hashed-password", Role.USER);
        when(userService.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(),
                user.getHashedPassword())).thenReturn(true);
        when(accessTokenService.generateToken(user)).thenReturn("access-token");
        when(refreshTokenService.create(user.getEmail()))
                .thenReturn("refresh-token");

        ResponseEntity<?> response = service().handleSignIn(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new AuthResponseDTO("access-token", "refresh-token",
                "user", "user@example.com", "USER"), response.getBody());
    }

    @Test
    void signInRejectsDeactivatedAccountWithForbiddenResponse() {
        SignInDTO request = new SignInDTO("banned@example.com", "password");
        User user = new User(null, request.getEmail(), "banned_user",
                "hashed-password", AuthenticationProvider.LOCAL, Role.USER,
                Status.DEACTIVATED, null, null);
        when(userService.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(),
                user.getHashedPassword())).thenReturn(true);

        ResponseEntity<?> response = service().handleSignIn(request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(Map.of(
                "error", "Account deactivated",
                "code", "ACCOUNT_DEACTIVATED"), response.getBody());
        verify(accessTokenService, never()).generateToken(any());
        verify(refreshTokenService, never()).create(any());
    }

    @Test
    void signUpRejectsExistingEmail() {
        SignUpDTO request =
                new SignUpDTO("existing@example.com", "existing", "password");
        when(userService.existsByEmail(request.getEmail())).thenReturn(true);

        ResponseEntity<?> response = service().handleSignUp(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(Map.of("error", "User already exists"), response.getBody());
    }

    @Test
    void signUpRejectsMissingRequiredFields() {
        AuthService authService = service();

        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignUp(null).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignUp(new SignUpDTO(null, "user", "password"))
                        .getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignUp(new SignUpDTO("user@example.com", null,
                        "password")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleSignUp(new SignUpDTO("user@example.com", "user",
                        null)).getStatusCode());
    }

    @Test
    void signUpCreatesUserWithEncodedPasswordAndReturnsTokens() {
        SignUpDTO request = new SignUpDTO("new@example.com", "new_user",
                "password");
        User user = user(request.getEmail(), request.getUsername(),
                "hashed-password", Role.USER);
        when(userService.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword()))
                .thenReturn("hashed-password");
        when(userService.createUser(request.getEmail(), request.getUsername(),
                "hashed-password", Role.USER)).thenReturn(user);
        when(accessTokenService.generateToken(user)).thenReturn("access-token");
        when(refreshTokenService.create(user.getEmail()))
                .thenReturn("refresh-token");

        ResponseEntity<?> response = service().handleSignUp(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(new AuthResponseDTO("access-token", "refresh-token",
                "new_user", "new@example.com", "USER"), response.getBody());
        verify(userService).createUser(eq(request.getEmail()),
                eq(request.getUsername()), eq("hashed-password"), eq(Role.USER));
    }

    @Test
    void googleSignInRejectsMissingToken() {
        AuthService authService = service();

        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleGoogleAuth(null).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleGoogleAuth(new GoogleAuthDTO(null))
                        .getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                authService.handleGoogleAuth(new GoogleAuthDTO(" "))
                        .getStatusCode());
    }

    @Test
    void refreshRejectsMissingToken() {
        AuthService authService = service();

        assertEquals(HttpStatus.UNAUTHORIZED,
                authService.handleRefresh(null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED,
                authService.handleRefresh(new RefreshTokenDTO(null))
                        .getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED,
                authService.handleRefresh(new RefreshTokenDTO(" "))
                        .getStatusCode());
    }

    @Test
    void refreshRejectsInvalidTokenWithUnauthorizedResponse() {
        when(refreshTokenService.validate("invalid-token"))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        ResponseEntity<?> response =
                service().handleRefresh(new RefreshTokenDTO("invalid-token"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid refresh token"),
                response.getBody());
    }

    @Test
    void refreshReturnsNewTokensForExistingUser() {
        User user = user("user@example.com", "user", "hashed-password", Role.USER);
        when(refreshTokenService.validate("refresh-token"))
                .thenReturn(user.getEmail());
        when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(accessTokenService.generateToken(user)).thenReturn("new-access-token");
        when(refreshTokenService.create(user.getEmail()))
                .thenReturn("new-refresh-token");

        ResponseEntity<?> response =
                service().handleRefresh(new RefreshTokenDTO("refresh-token"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new AuthResponseDTO("new-access-token", "new-refresh-token",
                "user", user.getEmail(), "USER"), response.getBody());
    }

    @Test
    void refreshRejectsTokenWhenUserNoLongerExists() {
        when(refreshTokenService.validate("refresh-token"))
                .thenReturn("missing@example.com");
        when(userService.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                service().handleRefresh(new RefreshTokenDTO("refresh-token"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid refresh token"),
                response.getBody());
    }

    @Test
    void refreshRejectsDeactivatedAccountWithForbiddenResponse() {
        User user = new User(null, "banned@example.com", "banned_user",
                "hashed-password", AuthenticationProvider.LOCAL, Role.USER,
                Status.DEACTIVATED, null, null);
        when(refreshTokenService.validate("valid-refresh-token"))
                .thenReturn("banned@example.com");
        when(userService.findByEmail("banned@example.com"))
                .thenReturn(Optional.of(user));

        ResponseEntity<?> response =
                service().handleRefresh(new RefreshTokenDTO("valid-refresh-token"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(Map.of(
                "error", "Account deactivated",
                "code", "ACCOUNT_DEACTIVATED"), response.getBody());
        verify(accessTokenService, never()).generateToken(any());
    }

    @Test
    void logoutRevokesTokenAndReturnsNoContent() {
        ResponseEntity<?> response =
                service().handleLogout(new RefreshTokenDTO("refresh-token"));

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(refreshTokenService).revoke("refresh-token");
    }

    @Test
    void logoutRejectsMissingToken() {
        AuthService authService = service();

        assertEquals(HttpStatus.UNAUTHORIZED,
                authService.handleLogout(null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED,
                authService.handleLogout(new RefreshTokenDTO(null))
                        .getStatusCode());
        ResponseEntity<?> response =
                authService.handleLogout(new RefreshTokenDTO(" "));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid refresh token"), response.getBody());
    }

    private static User user(String email, String username, String password,
            Role role) {
        return new User(null, email, username, password,
                AuthenticationProvider.LOCAL, role, Status.ACTIVATED, null,
                null);
    }
}
