package com.sweetpotato.anywherewithyou.authentication.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDTO;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@Service
public class AuthService {
    private static final Logger logger =
            LoggerFactory.getLogger(AuthService.class);

    private final UserService userDetailsService;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final String googleClientId;

    public AuthService(RefreshTokenService refreshTokenService,
            UserService userDetailsService,
            AccessTokenService accessTokenService,
            PasswordEncoder passwordEncoder,
            @Value("${google.client-id}") String googleClientId) {
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
        this.accessTokenService = accessTokenService;
        this.passwordEncoder = passwordEncoder;
        this.googleClientId = googleClientId;
    }

    public ResponseEntity<?> handleSignIn(SignInDTO request) {
        logger.info("HTTP POST /auth/signin received");
        if (request == null || request.getEmail() == null
                || request.getPassword() == null) {
            logger.warn("Password sign-in rejected: request body or required fields are missing");
            return ResponseEntity.badRequest().body(Map.of("error",
                    "Email and password are required"));
        }

        Optional<User> user = userDetailsService.findByEmail(request.getEmail());
        if (user.isEmpty() || !passwordEncoder.matches(request.getPassword(),
                user.get().getHashedPassword())) {
            logger.warn("Password sign-in rejected: invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }
        if (user.get().getStatus() == Status.DEACTIVATED) {
            logger.warn("Password sign-in rejected: account is deactivated");
            return deactivatedAccountResponse();
        }

        ResponseEntity<?> response =
                ResponseEntity.ok(issueTokens(user.get()));
        logCompletion("/auth/signin", response);
        return response;
    }

    public ResponseEntity<?> handleSignUp(SignUpDTO request) {
        logger.info("HTTP POST /auth/signup received");
        if (request == null || request.getEmail() == null
                || request.getUsername() == null
                || request.getPassword() == null) {
            logger.warn("Account registration rejected: request body or required fields are missing");
            return ResponseEntity.badRequest().body(Map.of("error",
                    "Email, username, and password are required"));
        }
        if (userDetailsService.existsByEmail(request.getEmail())) {
            logger.warn("Account registration rejected: email already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "User already exists"));
        }

        User user = userDetailsService.createUser(request.getEmail(),
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()), Role.USER);
        ResponseEntity<?> response = ResponseEntity.status(HttpStatus.CREATED)
                .body(issueTokens(user));
        logCompletion("/auth/signup", response);
        return response;
    }

    public ResponseEntity<?> handleGoogleAuth(GoogleAuthDTO request) {
        logger.info("HTTP POST /auth/google received");
        if (request == null || request.getIdToken() == null
                || request.getIdToken().isBlank()) {
            logger.warn("Google sign-in rejected: missing ID token");
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Google ID token is required"));
        }

        GoogleIdToken verifiedToken;
        try {
            verifiedToken = verifyGoogleToken(request.getIdToken());
        } catch (GeneralSecurityException | IOException exception) {
            logger.error("Google sign-in failed while verifying ID token",
                    exception);
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred.");
            problem.setTitle("Internal Server Error");
            problem.setProperty("timestamp", Instant.now());
            return ResponseEntity.internalServerError()
                    .body(problem);
        }
        if (verifiedToken == null) {
            logger.warn("Google sign-in rejected: invalid Google token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Google token"));
        }

        User user = findOrCreateGoogleUser(verifiedToken.getPayload());
        if (user.getStatus() == Status.DEACTIVATED) {
            logger.warn("Google sign-in rejected: account is deactivated");
            return deactivatedAccountResponse();
        }
        ResponseEntity<?> response =
                ResponseEntity.ok(issueTokens(user));
        logCompletion("/auth/google", response);
        return response;
    }

    public ResponseEntity<?> handleRefresh(RefreshTokenDTO request) {
        logger.info("HTTP POST /auth/refresh received");
        if (request == null || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {
            logger.warn("Refresh-token request rejected: refresh token is missing");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }

        try {
            ResponseEntity<?> response =
                    ResponseEntity.ok(refresh(request.getRefreshToken()));
            logCompletion("/auth/refresh", response);
            return response;
        } catch (ResponseStatusException exception) {
            logger.warn("HTTP POST /auth/refresh failed: {}",
                    exception.getStatusCode());
            if (exception.getStatusCode() == HttpStatus.FORBIDDEN) {
                return deactivatedAccountResponse();
            }
            return ResponseEntity.status(exception.getStatusCode())
                    .body(Map.of("error", "Invalid refresh token"));
        }
    }

    public ResponseEntity<?> handleLogout(RefreshTokenDTO request) {
        logger.info("HTTP POST /auth/logout received");
        if (request == null || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {
            logger.warn("Logout rejected: refresh token is missing");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
        String raw = request.getRefreshToken();
        refreshTokenService.revoke(raw);
        logger.info("Logout succeeded");
        return ResponseEntity.noContent().build();
    }

    private AuthResponseDTO issueTokens(User user) {
        logger.debug("Issuing access and refresh tokens");
        return new AuthResponseDTO(accessTokenService.generateToken(user),
                refreshTokenService.create(user.getEmail()), user.getName(),
                user.getEmail(), user.getRole().name());
    }

    private AuthResponseDTO refresh(String raw) {
        logger.debug("Validating refresh token");
        String email = refreshTokenService.validate(raw);
        User user = userDetailsService.findByEmail(email).orElseThrow(() -> {
            logger.warn("Refresh rejected: token owner no longer exists");
            return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        });
        if (user.getStatus() == Status.DEACTIVATED) {
            logger.warn("Refresh rejected: account is deactivated");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Account deactivated");
        }
        logger.info("Refresh-token validation succeeded");
        return issueTokens(user);
    }

    private ResponseEntity<Map<String, String>> deactivatedAccountResponse() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                        "error", "Account deactivated",
                        "code", "ACCOUNT_DEACTIVATED"));
    }

    private GoogleIdToken verifyGoogleToken(String idToken)
            throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier verifier =
                new GoogleIdTokenVerifier.Builder(new NetHttpTransport(),
                        GsonFactory.getDefaultInstance())
                                .setAudience(List.of(googleClientId))
                                .build();
        return verifier.verify(idToken);
    }

    private User findOrCreateGoogleUser(GoogleIdToken.Payload payload) {
        String email = payload.getEmail();
        Optional<User> user = userDetailsService.findByEmail(email);
        if (user.isPresent()) {
            return user.get();
        }

        String username = (String) payload.get("name");
        return userDetailsService.createUser(email,
                username != null ? username : email,
                passwordEncoder.encode(UUID.randomUUID().toString()),
                Role.USER);
    }

    private void logCompletion(String endpoint, ResponseEntity<?> response) {
        logger.info("HTTP POST {} completed with status {}", endpoint,
                response.getStatusCode().value());
    }
}
