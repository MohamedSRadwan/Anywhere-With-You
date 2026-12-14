package com.sweetpotato.anywherewithyou.shared.exception;

import java.time.Instant;

import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
	private static final Logger log =
			LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Catches custom ResourceNotFoundException -> 404 Not Found
	@ExceptionHandler(ResourceNotFoundException.class)
	public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
		log.warn("Resource not found: {}", ex.getMessage());

		ProblemDetail problem =
				ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Resource Not Found");
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
		log.warn("Access denied: {}", ex.getClass().getSimpleName());

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.FORBIDDEN,
				"You do not have permission to access this resource.");
		problem.setTitle("Forbidden");
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}

	@ExceptionHandler(InvalidJourneyRequestException.class)
	public ProblemDetail handleInvalidJourneyRequest(InvalidJourneyRequestException ex) {
		log.warn("Invalid journey request: {}", ex.getMessage());

		ProblemDetail problem =
				ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problem.setTitle("Invalid Journey Request");
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}

	// Catch-all for unexpected bugs -> 500 Internal Server Error
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleGenericException(Exception ex) {
		log.error("Unexpected error occurred", ex);

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
		problem.setTitle("Internal Server Error");
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}



	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = handleValidation(ex);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
	}

	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		String detail = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + " " + e.getDefaultMessage()).findFirst()
				.orElse("Invalid request");

		ProblemDetail problem =
				ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
		problem.setTitle("Validation Failed");
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
