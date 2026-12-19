package com.sweetpotato.anywherewithyou.authentication.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

	@BeforeEach
	void stubDummyPasswordEncoding() {
		// AuthService encodes a dummy password in its constructor.
		when(passwordEncoder.encode(anyString())).thenReturn("dummy-hash");
	}

	private AuthService service() {
		return new AuthService(refreshTokenService, userService,
				accessTokenService, passwordEncoder, "google-client-id");
	}

	@Test
	void signInRejectsMissingBody() {
		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class, () -> service().handleSignIn(null));

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	@Test
	void signInRejectsMissingEmailOrPassword() {
		AuthService authService = service();

		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignIn(
								new SignInDto(null, "password")))
						.getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignIn(
								new SignInDto("user@example.com", null)))
						.getStatusCode());
	}

	@Test
	void signInRejectsUnknownEmail() {
		SignInDto request = new SignInDto("missing@example.com", "password");
		when(userService.findByEmail(request.getEmail()))
				.thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleSignIn(request));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
		// The dummy hash must still be checked to avoid a timing side channel.
		verify(passwordEncoder).matches(eq(request.getPassword()),
				eq("dummy-hash"));
	}

	@Test
	void signInRejectsIncorrectPassword() {
		SignInDto request = new SignInDto("user@example.com", "wrong-password");
		User user = user(request.getEmail(), "user", "hashed-password",
				UserRole.USER);
		when(userService.findByEmail(request.getEmail()))
				.thenReturn(Optional.of(user));
		when(passwordEncoder.matches(request.getPassword(),
				user.getPasswordHash())).thenReturn(false);

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleSignIn(request));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
	}

	@Test
	void signInReturnsTokensForValidCredentials() {
		SignInDto request = new SignInDto("user@example.com", "password");
		User user = user(request.getEmail(), "user", "hashed-password",
				UserRole.USER);
		when(userService.findByEmail(request.getEmail()))
				.thenReturn(Optional.of(user));
		when(passwordEncoder.matches(request.getPassword(),
				user.getPasswordHash())).thenReturn(true);
		when(accessTokenService.generateToken(user)).thenReturn("access-token");
		when(refreshTokenService.create(user.getEmail()))
				.thenReturn("refresh-token");

		AuthResponseDto response = service().handleSignIn(request);

		assertEquals(new AuthResponseDto("access-token", "refresh-token",
				"user", "user@example.com", "USER"), response);
	}

	@Test
	void signInRejectsGoogleOnlyAccountWithPasswordLogin() {
		SignInDto request = new SignInDto("google@example.com", "password");
		User user = new User(null, request.getEmail(), "google_user", null,
				AuthenticationProvider.GOOGLE, UserRole.USER,
				UserStatus.ACTIVATED, null, null);
		when(userService.findByEmail(request.getEmail()))
				.thenReturn(Optional.of(user));

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleSignIn(request));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
	}

	@Test
	void signInRejectsDeactivatedAccountWithForbiddenResponse() {
		SignInDto request = new SignInDto("banned@example.com", "password");
		User user = new User(null, request.getEmail(), "banned_user",
				"hashed-password", AuthenticationProvider.LOCAL, UserRole.USER,
				UserStatus.DEACTIVATED, null, null);
		when(userService.findByEmail(request.getEmail()))
				.thenReturn(Optional.of(user));
		when(passwordEncoder.matches(request.getPassword(),
				user.getPasswordHash())).thenReturn(true);

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleSignIn(request));

		assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
		verify(accessTokenService, never()).generateToken(any());
		verify(refreshTokenService, never()).create(any());
	}

	@Test
	void signUpRejectsExistingEmail() {
		SignUpDto request = new SignUpDto("existing@example.com", "existing",
				"password123");
		when(userService.existsByEmail(request.getEmail())).thenReturn(true);

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleSignUp(request));

		assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
	}

	@Test
	void signUpRejectsMissingRequiredFields() {
		AuthService authService = service();

		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignUp(null)).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignUp(
								new SignUpDto(null, "user", "password123")))
						.getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignUp(
								new SignUpDto("user@example.com", null,
										"password123")))
						.getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleSignUp(
								new SignUpDto("user@example.com", "user", null)))
						.getStatusCode());
	}

	@Test
	void signUpCreatesUserWithEncodedPasswordAndReturnsTokens() {
		SignUpDto request = new SignUpDto("new@example.com", "new_user",
				"password123");
		User user = user(request.getEmail(), request.getUsername(),
				"hashed-password", UserRole.USER);
		when(userService.existsByEmail(request.getEmail())).thenReturn(false);
		when(passwordEncoder.encode(request.getPassword()))
				.thenReturn("hashed-password");
		when(userService.createUser(request.getEmail(), request.getUsername(),
				"hashed-password", UserRole.USER)).thenReturn(user);
		when(accessTokenService.generateToken(user)).thenReturn("access-token");
		when(refreshTokenService.create(user.getEmail()))
				.thenReturn("refresh-token");

		AuthResponseDto response = service().handleSignUp(request);

		assertEquals(new AuthResponseDto("access-token", "refresh-token",
				"new_user", "new@example.com", "USER"), response);
		verify(userService).createUser(eq(request.getEmail()),
				eq(request.getUsername()), eq("hashed-password"),
				eq(UserRole.USER));
	}

	@Test
	void googleSignInRejectsMissingToken() {
		AuthService authService = service();

		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleGoogleAuth(null)).getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleGoogleAuth(
								new GoogleAuthDto(null)))
						.getStatusCode());
		assertEquals(HttpStatus.BAD_REQUEST,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleGoogleAuth(
								new GoogleAuthDto(" ")))
						.getStatusCode());
	}

	@Test
	void refreshRejectsMissingToken() {
		AuthService authService = service();

		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleRefresh(null)).getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleRefresh(
								new RefreshTokenDto(null)))
						.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleRefresh(
								new RefreshTokenDto(" ")))
						.getStatusCode());
	}

	@Test
	void refreshRejectsInvalidTokenWithUnauthorizedResponse() {
		when(refreshTokenService.validate("invalid-token"))
				.thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleRefresh(
						new RefreshTokenDto("invalid-token")));

		assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
	}

	@Test
	void refreshRejectsDeactivatedAccountWithForbiddenResponse() {
		User user = new User(null, "banned@example.com", "banned_user",
				"hashed-password", AuthenticationProvider.LOCAL, UserRole.USER,
				UserStatus.DEACTIVATED, null, null);
		when(refreshTokenService.validate("valid-refresh-token"))
				.thenReturn("banned@example.com");
		when(userService.findByEmail("banned@example.com"))
				.thenReturn(Optional.of(user));

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> service().handleRefresh(
						new RefreshTokenDto("valid-refresh-token")));

		assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
		verify(accessTokenService, never()).generateToken(any());
	}

	@Test
	void refreshRotatesAndReturnsTokens() {
		User user = user("user@example.com", "user", "hashed-password",
				UserRole.USER);
		when(refreshTokenService.validate("refresh-token"))
				.thenReturn("user@example.com");
		when(userService.findByEmail("user@example.com"))
				.thenReturn(Optional.of(user));
		when(accessTokenService.generateToken(user)).thenReturn("new-access");
		when(refreshTokenService.create("user@example.com"))
				.thenReturn("new-refresh");

		AuthResponseDto response = service()
				.handleRefresh(new RefreshTokenDto("refresh-token"));

		assertEquals("new-access", response.accessToken());
		assertEquals("new-refresh", response.refreshToken());
	}

	@Test
	void logoutRevokesTokenAndReturnsNoContent() {
		ResponseEntity<Void> response = service()
				.handleLogout(new RefreshTokenDto("refresh-token"));

		assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
		verify(refreshTokenService).revoke("refresh-token");
	}

	@Test
	void logoutRejectsMissingToken() {
		AuthService authService = service();

		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleLogout(null)).getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleLogout(
								new RefreshTokenDto(null)))
						.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED,
				assertThrows(ResponseStatusException.class,
						() -> authService.handleLogout(
								new RefreshTokenDto(" ")))
						.getStatusCode());
	}

	private static User user(String email, String username, String password,
			UserRole role) {
		return new User(null, email, username, password,
				AuthenticationProvider.LOCAL, role, UserStatus.ACTIVATED, null,
				null);
	}
}
