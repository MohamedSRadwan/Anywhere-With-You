package com.sweetpotato.anywherewithyou.asset.exception;

import java.net.URI;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class AssetExceptionHandler {
	private static final Logger log =
			LoggerFactory.getLogger(AssetExceptionHandler.class);

	@ExceptionHandler(InvalidAssetException.class)
	ProblemDetail handleInvalidAsset(InvalidAssetException exception) {
		return problem(HttpStatus.BAD_REQUEST, "Invalid Asset", "invalid-asset",
				exception.getMessage());
	}

	@ExceptionHandler(AssetTooLargeException.class)
	ProblemDetail handleTooLarge(AssetTooLargeException exception) {
		return problem(HttpStatus.CONTENT_TOO_LARGE, "Asset Too Large",
				"asset-too-large", exception.getMessage());
	}

	@ExceptionHandler(UnsupportedAssetTypeException.class)
	ProblemDetail handleUnsupportedType(UnsupportedAssetTypeException exception) {
		return problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported Asset Type",
				"unsupported-asset-type", exception.getMessage());
	}

	@ExceptionHandler(AssetStorageException.class)
	ProblemDetail handleStorageFailure(AssetStorageException exception) {
		log.error("Object storage failure", exception);
		return problem(HttpStatus.SERVICE_UNAVAILABLE, "Storage Unavailable",
				"storage-unavailable",
				"The file could not be stored right now. Please try again.");
	}

	private ProblemDetail problem(HttpStatus status, String title,
			String errorType, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		problem.setType(URI.create("https://api.example.com/errors/" + errorType));
		problem.setProperty("timestamp", Instant.now());
		return problem;
	}
}
