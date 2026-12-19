package com.sweetpotato.anywherewithyou.authentication.controller;

import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDto;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDto;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDto;
import com.sweetpotato.anywherewithyou.authentication.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    private static final AuthResponseDto AUTH_RESPONSE = new AuthResponseDto(
            "access-token", "refresh-token", "user", "user@example.com", "USER");

    @Mock
    private AuthService authService;

    private LoginController controller() {
        return new LoginController(authService);
    }

    @Test
    void signInDelegatesToAuthService() {
        SignInDto request = new SignInDto("user@example.com", "password");
        when(authService.handleSignIn(request)).thenReturn(AUTH_RESPONSE);

        assertEquals(ResponseEntity.ok(AUTH_RESPONSE),
                controller().signIn(request));

        verify(authService).handleSignIn(request);
    }

    @Test
    void signUpDelegatesToAuthService() {
        SignUpDto request = new SignUpDto("user@example.com", "user",
                "password123");
        when(authService.handleSignUp(request)).thenReturn(AUTH_RESPONSE);

        assertEquals(ResponseEntity.status(HttpStatus.CREATED).body(AUTH_RESPONSE),
                controller().signUp(request));

        verify(authService).handleSignUp(request);
    }

    @Test
    void googleSignInDelegatesToAuthService() {
        GoogleAuthDto request = new GoogleAuthDto("id-token");
        when(authService.handleGoogleAuth(request)).thenReturn(AUTH_RESPONSE);

        assertEquals(ResponseEntity.ok(AUTH_RESPONSE),
                controller().googleSignIn(request));

        verify(authService).handleGoogleAuth(request);
    }

    @Test
    void refreshDelegatesToAuthService() {
        RefreshTokenDto request = new RefreshTokenDto("refresh-token");
        when(authService.handleRefresh(request)).thenReturn(AUTH_RESPONSE);

        assertEquals(ResponseEntity.ok(AUTH_RESPONSE),
                controller().refresh(request));

        verify(authService).handleRefresh(request);
    }

    @Test
    void logoutDelegatesToAuthService() {
        RefreshTokenDto request = new RefreshTokenDto("refresh-token");
        ResponseEntity<Void> expected = ResponseEntity.noContent().build();
        when(authService.handleLogout(request)).thenReturn(expected);

        assertSame(expected, controller().logout(request));

        verify(authService).handleLogout(request);
    }
}
