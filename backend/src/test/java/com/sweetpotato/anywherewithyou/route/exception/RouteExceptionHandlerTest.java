package com.sweetpotato.anywherewithyou.route.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class RouteExceptionHandlerTest {
	private final RouteExceptionHandler handler = new RouteExceptionHandler();

	@Test
	void mapsInvalidSnapRequestToBadRequestProblemDetail() {
		var before = Instant.now();

		var problem = handler.handleInvalidSnapRequest(
				new InvalidSnapRequestException("At least 2 points are required for road snapping"));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
		assertThat(problem.getTitle()).isEqualTo("Invalid Snap Request");
		assertThat(problem.getDetail()).isEqualTo("At least 2 points are required for road snapping");
		assertThat(problem.getType()).isEqualTo(URI.create("https://api.example.com/errors/invalid-snap-request"));
		assertThat(problem.getProperties()).containsKey("timestamp");
		assertThat((Instant) problem.getProperties().get("timestamp")).isBetween(before, Instant.now());
	}

	@Test
	void mapsRoadSnappingUnavailableToServiceUnavailableProblemDetail() {
		var problem = handler.handleRoadSnappingUnavailable(
				new RoadSnappingUnavailableException("Road snapping is unavailable"));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
		assertThat(problem.getTitle()).isEqualTo("Road Snapping Unavailable");
		assertThat(problem.getDetail()).isEqualTo("Road snapping is unavailable");
		assertThat(problem.getType())
				.isEqualTo(URI.create("https://api.example.com/errors/road-snapping-unavailable"));
		assertThat(problem.getProperties()).containsKey("timestamp");
	}

	@Test
	void mapsInvalidRouteSubmissionToBadRequestProblemDetail() {
		var problem = handler.handleInvalidRouteSubmission(
				new InvalidRouteSubmissionException("An English or Arabic route title is required."));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
		assertThat(problem.getTitle()).isEqualTo("Invalid Route Submission");
		assertThat(problem.getDetail()).isEqualTo("An English or Arabic route title is required.");
		assertThat(problem.getType())
				.isEqualTo(URI.create("https://api.example.com/errors/invalid-route-submission"));
		assertThat(problem.getProperties()).containsKey("timestamp");
	}

	@Test
	void mapsDuplicateRouteToConflictProblemDetail() {
		var problem = handler.handleDuplicateRoute(
				new DuplicateRouteException("A route with this title already exists."));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
		assertThat(problem.getTitle()).isEqualTo("Route Already Exists");
		assertThat(problem.getDetail()).isEqualTo("A route with this title already exists.");
		assertThat(problem.getType()).isEqualTo(URI.create("https://api.example.com/errors/duplicate-route"));
		assertThat(problem.getProperties()).containsKey("timestamp");
	}
}
