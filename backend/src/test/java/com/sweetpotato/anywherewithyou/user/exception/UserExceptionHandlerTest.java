package com.sweetpotato.anywherewithyou.user.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class UserExceptionHandlerTest {
	private final UserExceptionHandler handler = new UserExceptionHandler();

	@Test
	@DisplayName("maps UserNotFoundException to a 401 ProblemDetail with generic message")
	void mapsToProblemDetail() {
		var before = Instant.now();

		var problem = handler
				.handleUserNotFound(new UserNotFoundException("ghost@example.com"));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
		assertThat(problem.getTitle()).isEqualTo("User Not Found");
		assertThat(problem.getDetail()).isEqualTo("Account no longer exists");
		assertThat(problem.getType())
				.isEqualTo(URI.create("https://api.example.com/errors/user-not-found"));
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
		assertThat((Instant) problem.getProperties().get("timestamp"))
				.isBetween(before, Instant.now());
	}

	@Test
	@DisplayName("userNotFound does not leak lookup key in detail")
	void doesNotLeakLookupKey() {
		var problem = handler
				.handleUserNotFound(new UserNotFoundException("ghost@example.com"));

		assertThat(problem.getDetail()).doesNotContain("ghost@example.com");
	}
}
