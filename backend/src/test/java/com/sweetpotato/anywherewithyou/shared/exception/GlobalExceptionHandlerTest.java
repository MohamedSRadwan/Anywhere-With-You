package com.sweetpotato.anywherewithyou.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {
	private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

	@Test
	@DisplayName("maps ResourceNotFoundException to 404 ProblemDetail")
	void resourceNotFoundMapsTo404() {
		ProblemDetail problem = handler
				.handleNotFound(new ResourceNotFoundException("Entity not found"));

		assertEquals(HttpStatus.NOT_FOUND.value(), problem.getStatus());
		assertEquals("Resource Not Found", problem.getTitle());
		assertEquals("Entity not found", problem.getDetail());
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
	}

	@Test
	@DisplayName("maps access denied to 403 ProblemDetail")
	void accessDeniedMapsTo403() {
		ProblemDetail problem =
				handler.handleAccessDenied(new AccessDeniedException("denied"));

		assertEquals(HttpStatus.FORBIDDEN.value(), problem.getStatus());
		assertEquals("Forbidden", problem.getTitle());
		assertEquals("You do not have permission to access this resource.",
				problem.getDetail());
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
	}

	@Test
	@DisplayName("maps generic Exception to 500 ProblemDetail")
	void genericExceptionMapsTo500() {
		ProblemDetail problem = handler
				.handleGenericException(new RuntimeException("database crashed"));

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), problem.getStatus());
		assertEquals("Internal Server Error", problem.getTitle());
		assertEquals("An unexpected error occurred.", problem.getDetail());
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
	}

	@Test
	@DisplayName("maps validation error to 400 ProblemDetail with field error")
	void validationErrorMapsTo400WithFirstFieldError() throws Exception {
		BeanPropertyBindingResult binding =
				new BeanPropertyBindingResult(new Object(), "updateProfileDTO");
		binding.addError(new FieldError("updateProfileDTO", "username",
				"size must be between 1 and 100"));

		MethodParameter parameter =
				new MethodParameter(GlobalExceptionHandlerTest.class
						.getDeclaredMethod("dummy", String.class), 0);
		MethodArgumentNotValidException ex =
				new MethodArgumentNotValidException(parameter, binding);

		ProblemDetail problem = handler.handleValidation(ex);

		assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
		assertEquals("Validation Failed", problem.getTitle());
		assertEquals("username size must be between 1 and 100",
				problem.getDetail());
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
	}

	@Test
	@DisplayName("validation with no field errors falls back to generic message")
	void validationWithNoFieldErrorsFallsBackToGenericMessage() throws Exception {
		BeanPropertyBindingResult binding =
				new BeanPropertyBindingResult(new Object(), "updateProfileDTO");

		MethodParameter parameter =
				new MethodParameter(GlobalExceptionHandlerTest.class
						.getDeclaredMethod("dummy", String.class), 0);
		MethodArgumentNotValidException ex =
				new MethodArgumentNotValidException(parameter, binding);

		ProblemDetail problem = handler.handleValidation(ex);

		assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
		assertEquals("Validation Failed", problem.getTitle());
		assertEquals("Invalid request", problem.getDetail());
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
	}

	@SuppressWarnings("unused")
	private void dummy(String ignored) {}
}
