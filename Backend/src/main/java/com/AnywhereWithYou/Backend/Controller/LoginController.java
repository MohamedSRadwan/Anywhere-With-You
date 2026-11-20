package com.AnywhereWithYou.Backend.Controller;

import java.security.GeneralSecurityException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AnywhereWithYou.Backend.DTO.GoogleAuthDTO;
import com.AnywhereWithYou.Backend.DTO.RefreshTokenDTO;
import com.AnywhereWithYou.Backend.DTO.LoginDTO;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.Service.AuthService;
import com.AnywhereWithYou.Backend.Service.UserService;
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
        User user = userDetailsService.findByEmail(loginDTO.getEmail());
        if (user == null 
            || !passwordEncoder.matches(loginDTO.getPassword(), user.getHashedPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }
        return ResponseEntity.ok(authService.issueTokens(user));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody LoginDTO loginDTO) {
        if (userDetailsService.existsByEmail(loginDTO.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "User already exists"));
        }
        User user = userDetailsService.createUser(
                loginDTO.getEmail(),
                loginDTO.getUsername(),
                passwordEncoder.encode(loginDTO.getPassword()),
                Role.USER);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.issueTokens(user));
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleSignIn(@RequestBody GoogleAuthDTO request)
            throws GeneralSecurityException, IOException {
        ResponseEntity<?> validationError = validateGoogleRequest(request);
        if (validationError != null) {
            return validationError;
        }

        GoogleIdToken verifiedToken = verifyGoogleToken(request.getIdToken());
        if (verifiedToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Google token"));
        }

        User user = findOrCreateGoogleUser(verifiedToken.getPayload());
        return ResponseEntity.ok(authService.issueTokens(user));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshTokenDTO request) {
        if (request == null 
            || request.getRefreshToken() == null
            || request.getRefreshToken().isBlank()
        ) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
        return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshTokenDTO request) {
        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }

        authService.logout(request.getRefreshToken());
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