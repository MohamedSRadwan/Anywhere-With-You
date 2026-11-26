package com.AnywhereWithYou.Backend.authentication.controller;

import java.security.GeneralSecurityException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AnywhereWithYou.Backend.authentication.DTO.GoogleAuthDTO;
import com.AnywhereWithYou.Backend.authentication.DTO.RefreshTokenDTO;
import com.AnywhereWithYou.Backend.authentication.DTO.LoginDTO;
import com.AnywhereWithYou.Backend.user.enums.Role;
import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.authentication.service.AuthService;
import com.AnywhereWithYou.Backend.user.service.UserService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;

@CrossOrigin(originPatterns = {
        "http://localhost:[*]",
        "http://127.0.0.1:[*]"
}

) // Allow requests from flutter on any port
@RestController
@RequestMapping("/auth")
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final PasswordEncoder passwordEncoder;
    private final UserService userDetailsService;
    private final AuthService authService;

    @Value("${google.client-id}")
    private String googleClientId;

    @Autowired
    public LoginController(
            PasswordEncoder passwordEncoder,
            UserService userDetailsService,
            AuthService authService) {
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.authService = authService;
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody LoginDTO loginDTO) {
        logger.info("HTTP POST /auth/signin received");
        if (loginDTO == null || loginDTO.getEmail() == null || loginDTO.getPassword() == null) {
            logger.warn("Password sign-in rejected: request body or required fields are missing");
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required"));
        }
        User user = userDetailsService.findByEmail(loginDTO.getEmail());
        if (user == null
                || !passwordEncoder.matches(loginDTO.getPassword(), user.getHashedPassword())) {
            logger.warn("Password sign-in rejected: invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }
        ResponseEntity<?> response = ResponseEntity.ok(authService.issueTokens(user));
        logger.info("HTTP POST /auth/signin completed with status {}", response.getStatusCode().value());
        return response;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody LoginDTO loginDTO) {
        logger.info("HTTP POST /auth/signup received");
        if (loginDTO == null
                || loginDTO.getEmail() == null
                || loginDTO.getUsername() == null
                || loginDTO.getPassword() == null) {
            logger.warn("Account registration rejected: request body or required fields are missing");
            return ResponseEntity.badRequest().body(Map.of("error", "Email, username, and password are required"));
        }
        if (userDetailsService.existsByEmail(loginDTO.getEmail())) {
            logger.warn("Account registration rejected: email already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "User already exists"));
        }
        User user = userDetailsService.createUser(
                loginDTO.getEmail(),
                loginDTO.getUsername(),
                passwordEncoder.encode(loginDTO.getPassword()),
                Role.USER);
        ResponseEntity<?> response = ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.issueTokens(user));
        logger.info("HTTP POST /auth/signup completed with status {}", response.getStatusCode().value());
        return response;
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleSignIn(@RequestBody GoogleAuthDTO request)
            throws GeneralSecurityException, IOException {
        logger.info("HTTP POST /auth/google received");
        ResponseEntity<?> validationError = validateGoogleRequest(request);
        if (validationError != null) {
            logger.warn("Google sign-in rejected: missing ID token");
            return validationError;
        }

        GoogleIdToken verifiedToken;
        try {
            verifiedToken = verifyGoogleToken(request.getIdToken());
        } catch (GeneralSecurityException | IOException exception) {
            logger.error("Google sign-in failed while verifying ID token", exception);
            throw exception;
        }
        if (verifiedToken == null) {
            logger.warn("Google sign-in rejected: invalid Google token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Google token"));
        }

        User user = findOrCreateGoogleUser(verifiedToken.getPayload());
        ResponseEntity<?> response = ResponseEntity.ok(authService.issueTokens(user));
        logger.info("HTTP POST /auth/google completed with status {}", response.getStatusCode().value());
        return response;
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenDTO request) {
        logger.info("HTTP POST /auth/refresh received");
        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()
        ) {
            logger.warn("Refresh-token request rejected: refresh token is missing");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
        try {
            ResponseEntity<?> response = ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
            logger.info("HTTP POST /auth/refresh completed with status {}", response.getStatusCode().value());
            return response;
        } catch (RuntimeException exception) {
            logger.warn(
                    "HTTP POST /auth/refresh failed: {}",
                    exception.getClass().getSimpleName());
            throw exception;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshTokenDTO request) {
        logger.info("HTTP POST /auth/logout received");
        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {
            logger.warn("Logout rejected: refresh token is missing");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }

        authService.logout(request.getRefreshToken());
        logger.info("Logout succeeded");
        return ResponseEntity.noContent().build();
    }


    private ResponseEntity<?> validateGoogleRequest(GoogleAuthDTO request) {
        if (request == null || request.getIdToken() == null || request.getIdToken().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Google ID token is required"));
        }
        return null;
    }

    private GoogleIdToken verifyGoogleToken(String idToken)
            throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                JacksonFactory.getDefaultInstance())
                .setAudience(List.of(googleClientId))
                .build();
        return verifier.verify(idToken);
    }

    private User findOrCreateGoogleUser(GoogleIdToken.Payload payload) {
        String email = payload.getEmail();
        User user = userDetailsService.findByEmail(email);
        if (user != null) {
            return user;
        }

        String username = (String) payload.get("name");
        return userDetailsService.createUser(
                email,
                username != null ? username : email,
                passwordEncoder.encode(UUID.randomUUID().toString()),
                Role.USER);
    }
}