package com.sweetpotato.anywherewithyou.authentication.controller;

import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDTO;
import com.sweetpotato.anywherewithyou.authentication.service.AuthService;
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

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userDetailsService;

    @Mock
    private AuthService authService;

    private LoginController controller() {
        return new LoginController(passwordEncoder, userDetailsService, authService);
    }

    @Test
    void signInRejectsMissingBody() {
        ResponseEntity<?> response = controller().signIn(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("error", "Email and password are required"), response.getBody());
    }

    @Test
    void signInReturnsUnauthorizedWhenUserNotFound() {
        SignInDTO login = new SignInDTO("missing@example.com", "password");
        when(userDetailsService.findByEmail(login.getEmail())).thenReturn(Optional.empty());

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid credentials"), response.getBody());
    }

    @Test
    void signInReturnsUnauthorizedForIncorrectPassword() {
        SignInDTO login = new SignInDTO("user@example.com", "wrong");
        User user = user(login.getEmail(), "user", "hashed-password", Role.USER);
        when(userDetailsService.findByEmail(login.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(login.getPassword(), user.getHashedPassword())).thenReturn(false);

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(passwordEncoder).matches(login.getPassword(), user.getHashedPassword());
    }

    @Test
    void signInReturnsTokenAndUserRoleForValidCredentials() {
        SignInDTO login = new SignInDTO("user@example.com", "password");
        User user = user(login.getEmail(), "user", "hashed-password", Role.USER);
        when(userDetailsService.findByEmail(login.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(login.getPassword(), user.getHashedPassword())).thenReturn(true);
        when(authService.issueTokens(user)).thenReturn(
                new AuthResponseDTO("jwt-token", "refresh-token", "user", "user@example.com", "USER"));

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                new AuthResponseDTO("jwt-token", "refresh-token", "user", "user@example.com", "USER"),
                response.getBody());
    }

    @Test
    void signInReturnsAdminRoleForAdminAccount() {
        SignInDTO login = new SignInDTO("admin@awy.local", "password");
        User admin = user(login.getEmail(), "admin", "hashed-password", Role.ADMIN);
        when(userDetailsService.findByEmail(login.getEmail())).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches(login.getPassword(), admin.getHashedPassword())).thenReturn(true);
        when(authService.issueTokens(admin)).thenReturn(
                new AuthResponseDTO("admin-token", "refresh-token", "admin", "admin@awy.local", "ADMIN"));

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                new AuthResponseDTO("admin-token", "refresh-token", "admin", "admin@awy.local", "ADMIN"),
                response.getBody());
    }

    @Test
    void signUpReturnsConflictWhenEmailAlreadyExists() {
        SignUpDTO login = new SignUpDTO("existing@example.com", "existing", "password");
        when(userDetailsService.existsByEmail(login.getEmail())).thenReturn(true);

        ResponseEntity<?> response = controller().signUp(login);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(Map.of("error", "User already exists"), response.getBody());
    }

    @Test
    void signUpEncodesPasswordCreatesUserWithUserRoleAndReturnsResponse() {
        SignUpDTO login = new SignUpDTO("new@example.com", "new_user", "password");
        User user = user(login.getEmail(), login.getUsername(), "hashed-password", Role.USER);
        when(userDetailsService.existsByEmail(login.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(login.getPassword())).thenReturn("hashed-password");
        when(userDetailsService.createUser(
                login.getEmail(), login.getUsername(), "hashed-password", Role.USER)).thenReturn(user);
        when(authService.issueTokens(user)).thenReturn(
                new AuthResponseDTO("jwt-token", "refresh-token", "new_user", "new@example.com", "USER"));

        ResponseEntity<?> response = controller().signUp(login);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(
                new AuthResponseDTO("jwt-token", "refresh-token", "new_user", "new@example.com", "USER"),
                response.getBody());
        verify(passwordEncoder).encode(login.getPassword());
        // The role is decided by the server, never by the request body.
        verify(userDetailsService).createUser(
                eq(login.getEmail()), eq(login.getUsername()), eq("hashed-password"), eq(Role.USER));
    }

    @Test
    void logoutRevokesRefreshToken() {
        RefreshTokenDTO request = new RefreshTokenDTO("refresh-token");

        ResponseEntity<?> response = controller().logout(request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(authService).logout("refresh-token");
    }

    @Test
    void logoutRejectsMissingRefreshToken() {
        ResponseEntity<?> response = controller().logout(new RefreshTokenDTO(" "));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid refresh token"), response.getBody());
    }

    private static User user(String email, String username, String password, Role role) {
        return new User(null, email, username, password,
                AuthenticationProvider.LOCAL,
                role, Status.ACTIVATED, null, null);
    }
}
