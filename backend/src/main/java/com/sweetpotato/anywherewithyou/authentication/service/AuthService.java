package com.sweetpotato.anywherewithyou.authentication.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.sweetpotato.anywherewithyou.authentication.dto.AuthResponseDto;
import com.sweetpotato.anywherewithyou.authentication.dto.GoogleAuthDto;
import com.sweetpotato.anywherewithyou.authentication.dto.RefreshTokenDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignInDto;
import com.sweetpotato.anywherewithyou.authentication.dto.SignUpDto;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@Service
public class AuthService {
	private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
	private static final int MAX_NAME_LENGTH = 100;

	private final UserService userDetailsService;
	private final AccessTokenService accessTokenService;
	private final RefreshTokenService refreshTokenService;
	private final PasswordEncoder passwordEncoder;
	private final String googleClientId;
	private final String dummyPasswordHash;

	public AuthService(
			RefreshTokenService refreshTokenService,
			UserService userDetailsService,
			AccessTokenService accessTokenService,
			PasswordEncoder passwordEncoder,
			@Value("${google.client-id}") String googleClientId) {
		this.refreshTokenService = refreshTokenService;
		this.userDetailsService = userDetailsService;
		this.accessTokenService = accessTokenService;
		this.passwordEncoder = passwordEncoder;
		this.googleClientId = googleClientId;
		// A valid hash used to equalize timing when the user does not exist.
		this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	public AuthResponseDto handleSignIn(SignInDto request) {
		if (request == null || isBlank(request.getEmail())
				|| isBlank(request.getPassword())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Email and password are required");
		}
		logger.info("Processing sign-in for: {}", request.getEmail());

		Optional<User> userOpt = userDetailsService.findByEmail(request.getEmail());
		User user = userOpt.orElse(null);

		boolean passwordMatches;
		if (user != null
				&& user.getAuthenticationProvider() == AuthenticationProvider.LOCAL) {
			passwordMatches = passwordEncoder.matches(request.getPassword(),
					user.getPasswordHash());
		} else {
			// Dummy hash keeps the timing identical to a real check.
			passwordEncoder.matches(request.getPassword(), dummyPasswordHash);
			passwordMatches = false;
		}

		if (user == null || !passwordMatches) {
			logger.warn("Sign-in rejected: invalid credentials for email {}",
					request.getEmail());
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid credentials");
		}

		if (user.getStatus() == UserStatus.DEACTIVATED) {
			logger.warn("Sign-in rejected: account is deactivated for email {}",
					request.getEmail());
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Account deactivated");
		}

		logger.info("Sign-in successful for: {}", request.getEmail());
		return issueTokens(user);
	}

	public AuthResponseDto handleSignUp(SignUpDto request) {
		if (request == null || isBlank(request.getEmail())
				|| isBlank(request.getUsername()) || isBlank(request.getPassword())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Email, username, and password are required");
		}
		logger.info("Processing sign-up for: {}", request.getEmail());

		if (userDetailsService.existsByEmail(request.getEmail())) {
			logger.warn("Sign-up rejected: email already exists");
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"User already exists");
		}

		User user = userDetailsService.createUser(
				request.getEmail(),
				request.getUsername(),
				passwordEncoder.encode(request.getPassword()),
				UserRole.USER);

		logger.info("Sign-up successful, issuing tokens for: {}", request.getEmail());
		return issueTokens(user);
	}

	public AuthResponseDto handleGoogleAuth(GoogleAuthDto request) {
		if (request == null || isBlank(request.getIdToken())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Google ID token is required");
		}
		logger.info("Processing Google sign-in");

		GoogleIdToken verifiedToken;
		try {
			verifiedToken = verifyGoogleToken(request.getIdToken());
		} catch (GeneralSecurityException | IOException exception) {
			logger.error("Google sign-in failed while verifying ID token", exception);
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"An unexpected error occurred");
		} catch (IllegalArgumentException exception) {
			logger.warn("Google sign-in rejected: malformed ID token");
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid Google token");
		}

		if (verifiedToken == null) {
			logger.warn("Google sign-in rejected: invalid Google token");
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid Google token");
		}

		User user = findOrCreateGoogleUser(verifiedToken.getPayload());

		if (user.getStatus() == UserStatus.DEACTIVATED) {
			logger.warn("Google sign-in rejected: account is deactivated");
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Account deactivated");
		}

		logger.info("Google sign-in successful for: {}", user.getEmail());
		return issueTokens(user);
	}

	@Transactional
	public AuthResponseDto handleRefresh(RefreshTokenDto request) {
		if (request == null || isBlank(request.getRefreshToken())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid refresh token");
		}
		logger.info("Processing token refresh");

		String email = refreshTokenService.validate(request.getRefreshToken());
		User user = userDetailsService.findByEmail(email).orElseThrow(() -> {
			logger.warn("Refresh rejected: token owner no longer exists");
			return new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid refresh token");
		});

		if (user.getStatus() == UserStatus.DEACTIVATED) {
			logger.warn("Refresh rejected: account is deactivated");
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Account deactivated");
		}

		logger.info("Refresh successful for: {}", email);
		return issueTokens(user);
	}

	public ResponseEntity<Void> handleLogout(RefreshTokenDto request) {
		if (request == null || isBlank(request.getRefreshToken())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Invalid refresh token");
		}
		logger.info("Processing logout");
		refreshTokenService.revoke(request.getRefreshToken());
		logger.info("Logout succeeded");
		return ResponseEntity.noContent().build();
	}

	private AuthResponseDto issueTokens(User user) {
		logger.debug("Issuing access and refresh tokens for: {}", user.getEmail());
		return new AuthResponseDto(
				accessTokenService.generateToken(user),
				refreshTokenService.create(user.getEmail()),
				user.getName(),
				user.getEmail(),
				user.getRole().name());
	}

	private GoogleIdToken verifyGoogleToken(String idToken)
			throws GeneralSecurityException, IOException {
		GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
				new NetHttpTransport(), GsonFactory.getDefaultInstance())
						.setAudience(List.of(googleClientId))
						.build();
		return verifier.verify(idToken);
	}

	private User findOrCreateGoogleUser(GoogleIdToken.Payload payload) {
		String email = payload.getEmail();

		Boolean emailVerified = payload.getEmailVerified();
		if (emailVerified == null || !emailVerified) {
			logger.warn("Google sign-in rejected: email is not verified by Google");
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Google email is not verified");
		}

		Optional<User> user = userDetailsService.findByEmail(email);
		if (user.isPresent()) {
			return user.get();
		}

		String username = (String) payload.get("name");
		if (isBlank(username)) {
			username = email;
		}
		if (username.length() > MAX_NAME_LENGTH) {
			username = username.substring(0, MAX_NAME_LENGTH);
		}

		return userDetailsService.createUser(
				email,
				username,
				null,
				UserRole.USER,
				AuthenticationProvider.GOOGLE);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
