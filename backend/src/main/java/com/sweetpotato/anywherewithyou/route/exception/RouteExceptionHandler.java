package com.sweetpotato.anywherewithyou.route.exception;

import java.net.URI;
import java.time.Instant;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.sweetpotato.anywherewithyou.contribution.controller.ContributionController;
import com.sweetpotato.anywherewithyou.route.controller.RoadSnapController;
import com.sweetpotato.anywherewithyou.route.controller.RouteController;

@RestControllerAdvice(assignableTypes = {
		RoadSnapController.class,
		ContributionController.class,
		RouteController.class
})
@Order(Ordered.HIGHEST_PRECEDENCE)
class RouteExceptionHandler {

	@ExceptionHandler(InvalidSnapRequestException.class)
	ProblemDetail handleInvalidSnapRequest(InvalidSnapRequestException exception) {
		return buildProblem(
				HttpStatus.BAD_REQUEST,
				"Invalid Snap Request",
				"invalid-snap-request",
				exception.getMessage());
	}

	@ExceptionHandler(RoadSnappingUnavailableException.class)
	ProblemDetail handleRoadSnappingUnavailable(RoadSnappingUnavailableException exception) {
		return buildProblem(
				HttpStatus.SERVICE_UNAVAILABLE,
				"Road Snapping Unavailable",
				"road-snapping-unavailable",
				exception.getMessage());
	}

	@ExceptionHandler(InvalidRouteSubmissionException.class)
	ProblemDetail handleInvalidRouteSubmission(InvalidRouteSubmissionException exception) {
		return buildProblem(
				HttpStatus.BAD_REQUEST,
				"Invalid Route Submission",
				"invalid-route-submission",
				exception.getMessage());
	}

	@ExceptionHandler(DuplicateRouteException.class)
	ProblemDetail handleDuplicateRoute(DuplicateRouteException exception) {
		return buildProblem(
				HttpStatus.CONFLICT,
				"Route Already Exists",
				"duplicate-route",
				exception.getMessage());
	}

	private static ProblemDetail buildProblem(
			HttpStatus status, String title, String errorSlug, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		problem.setType(URI.create("https://api.example.com/errors/" + errorSlug));
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
