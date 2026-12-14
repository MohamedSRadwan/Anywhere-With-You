package com.sweetpotato.anywherewithyou.gesture.exception;

import java.net.URI;
import java.time.Instant;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.sweetpotato.anywherewithyou.gesture.controller.GestureController;

@RestControllerAdvice(assignableTypes = GestureController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class GestureExceptionHandler {

	@ExceptionHandler(GestureInUseException.class)
	ProblemDetail handleInUse(GestureInUseException exception) {
		ProblemDetail problem = ProblemDetail
				.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Gesture In Use");
		problem
				.setType(URI.create("https://api.example.com/errors/gesture-in-use"));
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}

	@ExceptionHandler(UploadQuotaExceededException.class)
	ProblemDetail handleQuotaExceeded(UploadQuotaExceededException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.TOO_MANY_REQUESTS, exception.getMessage());
		problem.setTitle("Too Many Unused Uploads");
		problem.setType(
				URI.create("https://api.example.com/errors/upload-quota-exceeded"));
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
