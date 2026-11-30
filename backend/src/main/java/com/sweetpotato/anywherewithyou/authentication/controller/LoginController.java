package com.sweetpotato.anywherewithyou.authentication.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDTO;
import com.sweetpotato.anywherewithyou.authentication.service.AuthService;

@RestController
@RequestMapping("/auth")
public class LoginController {
    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody SignInDTO request) {
        return authService.handleSignIn(request);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody SignUpDTO request) {
        return authService.handleSignUp(request);
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleSignIn(@RequestBody GoogleAuthDTO request) {
        return authService.handleGoogleAuth(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenDTO request) {
        return authService.handleRefresh(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshTokenDTO request) {
        return authService.handleLogout(request);
    }
}
