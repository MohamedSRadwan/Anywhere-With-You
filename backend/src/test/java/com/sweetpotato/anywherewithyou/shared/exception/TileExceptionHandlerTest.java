package com.sweetpotato.anywherewithyou.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class TileExceptionHandlerTest {
	private final TileExceptionHandler handler = new TileExceptionHandler();

	@Test
	@DisplayName("maps InvalidTileCoordinateException to a 400 ProblemDetail")
	void mapsToProblemDetail() {
		var before = Instant.now();

		var problem = handler
				.handleInvalidTileCoordinate(new InvalidTileCoordinateException("bad tile"));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
		assertThat(problem.getTitle()).isEqualTo("Invalid Tile Coordinate");
		assertThat(problem.getDetail()).isEqualTo("bad tile");
		assertThat(problem.getType())
				.isEqualTo(URI.create("https://api.example.com/errors/invalid-tile-coordinate"));
		assertThat(problem.getProperties()).isNotNull().containsKey("timestamp");
		assertThat((Instant) problem.getProperties().get("timestamp"))
				.isBetween(before, Instant.now());
	}
}
