package com.sweetpotato.anywherewithyou.shared.exception;

import java.net.URI;
import java.time.Instant;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.sweetpotato.anywherewithyou.route.controller.RouteController;
import com.sweetpotato.anywherewithyou.road.controller.RoadController;

@RestControllerAdvice(assignableTypes = {RoadController.class, RouteController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
class TileExceptionHandler {
	@ExceptionHandler(InvalidTileCoordinateException.class)
	ProblemDetail handleInvalidTileCoordinate(
			InvalidTileCoordinateException exception) {
		ProblemDetail problem = ProblemDetail
				.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());

		problem.setTitle("Invalid Tile Coordinate");
		problem.setType(
				URI.create("https://api.example.com/errors/invalid-tile-coordinate"));
		problem.setProperty("timestamp", Instant.now());

		return problem;
	}
}
