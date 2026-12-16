package com.sweetpotato.anywherewithyou.gesture.exception;

import static org.assertj.core.api.Assertions.assertThat;
import java.net.URI;
import org.junit.jupiter.api.Test;

class GestureExceptionHandlerTest {

	@Test
	void mapsGestureInUseTo409() {
		var problem = new GestureExceptionHandler()
				.handleInUse(new GestureInUseException("in use"));

		assertThat(problem.getStatus()).isEqualTo(409);
		assertThat(problem.getTitle()).isEqualTo("Gesture In Use");
		assertThat(problem.getDetail()).isEqualTo("in use");
		assertThat(problem.getType()).isEqualTo(
				URI.create("https://api.example.com/errors/gesture-in-use"));
	}

	@Test
	void mapsQuotaExceededTo429() {
		var problem = new GestureExceptionHandler()
				.handleQuotaExceeded(new UploadQuotaExceededException("too many"));

		assertThat(problem.getStatus()).isEqualTo(429);
		assertThat(problem.getTitle()).isEqualTo("Too Many Unused Uploads");
		assertThat(problem.getDetail()).isEqualTo("too many");
		assertThat(problem.getType()).isEqualTo(
				URI.create("https://api.example.com/errors/upload-quota-exceeded"));
		assertThat(problem.getProperties()).containsKey("timestamp");
	}
}
