package com.sweetpotato.anywherewithyou.contribution.exception;

import java.net.URI;
import java.time.Instant;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sweetpotato.anywherewithyou.contribution.controller.AdminContributionController;

@RestControllerAdvice(assignableTypes = AdminContributionController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class ContributionExceptionHandler {

	@ExceptionHandler(ContributionAlreadyReviewedException.class)
	ProblemDetail handleAlreadyReviewed(ContributionAlreadyReviewedException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT, exception.getMessage());
		problem.setTitle("Contribution Already Reviewed");
		problem.setType(URI.create(
				"https://api.example.com/errors/contribution-already-reviewed"));
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
