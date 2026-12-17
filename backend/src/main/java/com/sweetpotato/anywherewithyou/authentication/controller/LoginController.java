package com.sweetpotato.anywherewithyou.authentication.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDto;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDto;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDto;
import com.sweetpotato.anywherewithyou.authentication.service.AuthService;

@RestController
@RequestMapping("/auth")
public class LoginController {
    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponseDto> signIn(@RequestBody @Valid SignInDto request) {
        return ResponseEntity.ok(authService.handleSignIn(request));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponseDto> signUp(@RequestBody @Valid SignUpDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.handleSignUp(request));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponseDto> googleSignIn(@RequestBody @Valid GoogleAuthDto request) {
        return ResponseEntity.ok(authService.handleGoogleAuth(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(@RequestBody @Valid RefreshTokenDto request) {
        return ResponseEntity.ok(authService.handleRefresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody @Valid RefreshTokenDto request) {
        return authService.handleLogout(request); // this one already returns ResponseEntity
    }
}