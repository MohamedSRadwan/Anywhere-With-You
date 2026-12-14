package com.sweetpotato.anywherewithyou.user.exception;

import java.net.URI;
import java.time.Instant;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.sweetpotato.anywherewithyou.user.controller.ProfileController;

@RestControllerAdvice(assignableTypes = ProfileController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class UserExceptionHandler {

	@ExceptionHandler(UserNotFoundException.class)
	public ProblemDetail handleUserNotFound(UserNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNAUTHORIZED, "Account no longer exists");

		problem.setTitle("User Not Found");
		problem.setType(URI.create("https://api.example.com/errors/user-not-found"));
		problem.setProperty("timestamp", Instant.now());

		return problem;
	}
}
