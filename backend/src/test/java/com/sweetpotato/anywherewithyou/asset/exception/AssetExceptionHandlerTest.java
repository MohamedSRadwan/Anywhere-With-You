package com.sweetpotato.anywherewithyou.asset.exception;

import static org.assertj.core.api.Assertions.assertThat;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class AssetExceptionHandlerTest {
	private final AssetExceptionHandler handler = new AssetExceptionHandler();

	@Test
	void mapsInvalidAssetTo400() {
		var problem = handler.handleInvalidAsset(new InvalidAssetException("empty"));

		assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
		assertThat(problem.getTitle()).isEqualTo("Invalid Asset");
		assertThat(problem.getDetail()).isEqualTo("empty");
		assertThat(problem.getType())
				.isEqualTo(URI.create("https://api.example.com/errors/invalid-asset"));
		assertThat(problem.getProperties()).containsKey("timestamp");
	}

	@Test
	void mapsTooLargeTo413() {
		var problem = handler.handleTooLarge(new AssetTooLargeException("big"));

		assertThat(problem.getStatus()).isEqualTo(413);
		assertThat(problem.getTitle()).isEqualTo("Asset Too Large");
		assertThat(problem.getDetail()).isEqualTo("big");
	}

	@Test
	void mapsUnsupportedTypeTo415() {
		var problem = handler
				.handleUnsupportedType(new UnsupportedAssetTypeException("nope"));

		assertThat(problem.getStatus()).isEqualTo(415);
		assertThat(problem.getTitle()).isEqualTo("Unsupported Asset Type");
		assertThat(problem.getDetail()).isEqualTo("nope");
	}

	@Test
	void mapsStorageFailureTo503WithoutLeakingInternals() {
		var problem = handler.handleStorageFailure(new AssetStorageException(
				"bucket awy-assets at http://internal:9000 refused",
				new RuntimeException()));

		assertThat(problem.getStatus()).isEqualTo(503);
		assertThat(problem.getTitle()).isEqualTo("Storage Unavailable");
		assertThat(problem.getDetail()).doesNotContain("internal", "awy-assets");
	}
}
