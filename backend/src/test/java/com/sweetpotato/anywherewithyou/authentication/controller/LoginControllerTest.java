package com.sweetpotato.anywherewithyou.authentication.controller;

import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDTO;
import com.sweetpotato.anywherewithyou.authentication.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private AuthService authService;

    private LoginController controller() {
        return new LoginController(authService);
    }

    @Test
    void signInDelegatesToAuthService() {
        SignInDTO request = new SignInDTO("user@example.com", "password");
        ResponseEntity<?> expected = ResponseEntity.ok().build();
        doReturn(expected).when(authService).handleSignIn(request);

        assertSame(expected, controller().signIn(request));

        verify(authService).handleSignIn(request);
    }

    @Test
    void signUpDelegatesToAuthService() {
        SignUpDTO request = new SignUpDTO("user@example.com", "user", "password");
        ResponseEntity<?> expected =
                ResponseEntity.status(HttpStatus.CREATED).build();
        doReturn(expected).when(authService).handleSignUp(request);

        assertSame(expected, controller().signUp(request));

        verify(authService).handleSignUp(request);
    }

    @Test
    void googleSignInDelegatesToAuthService() {
        GoogleAuthDTO request = new GoogleAuthDTO("id-token");
        ResponseEntity<?> expected = ResponseEntity.ok().build();
        doReturn(expected).when(authService).handleGoogleAuth(request);

        assertSame(expected, controller().googleSignIn(request));

        verify(authService).handleGoogleAuth(request);
    }

    @Test
    void refreshDelegatesToAuthService() {
        RefreshTokenDTO request = new RefreshTokenDTO("refresh-token");
        ResponseEntity<?> expected = ResponseEntity.ok().build();
        doReturn(expected).when(authService).handleRefresh(request);

        assertSame(expected, controller().refresh(request));

        verify(authService).handleRefresh(request);
    }

    @Test
    void logoutDelegatesToAuthService() {
        RefreshTokenDTO request = new RefreshTokenDTO("refresh-token");
        ResponseEntity<?> expected = ResponseEntity.noContent().build();
        doReturn(expected).when(authService).handleLogout(request);

        assertSame(expected, controller().logout(request));

        verify(authService).handleLogout(request);
    }
}
