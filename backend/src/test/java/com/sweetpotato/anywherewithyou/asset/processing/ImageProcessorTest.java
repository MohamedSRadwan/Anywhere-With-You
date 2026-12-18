package com.sweetpotato.anywherewithyou.asset.processing;

import static com.sweetpotato.anywherewithyou.asset.processing.ImageFixtures.contains;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.config.AssetProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetTooLargeException;

class ImageProcessorTest {
	private final ImageProcessor processor =
			new ImageProcessor(new AssetProperties(10_000, Duration.ofHours(1), 100));

	@Test
	void supportsOnlyImageContentTypes() {
		assertThat(processor.supports("image/png")).isTrue();
		assertThat(processor.supports("image/jpeg")).isTrue();
		assertThat(processor.supports("image/gif")).isTrue();
		assertThat(processor.supports("image/webp")).isTrue();
		assertThat(processor.supports("video/mp4")).isFalse();
		assertThat(processor.supports("image/svg+xml")).isFalse();
	}

	@Test
	void stripsMetadataFromEachFormat() {
		assertThat(contains(
				processor.process("image/jpeg", ImageFixtures.jpegWithMetadata(6)),
				"secret")).isFalse();
		assertThat(contains(
				processor.process("image/png", ImageFixtures.pngWithMetadata(3)),
				"secret")).isFalse();
		assertThat(contains(
				processor.process("image/webp", ImageFixtures.webpWithMetadata(8)),
				"secret")).isFalse();
	}

	@Test
	void storesGifsAsUploaded() {
		byte[] gif = ImageFixtures.image("gif", 33, 21);

		assertThat(processor.process("image/gif", gif)).isEqualTo(gif);
	}

	@Test
	void rejectsImagesWithTooManyPixels() {
		byte[] big = ImageFixtures.image("png", 200, 100); // 20,000 pixels

		assertThrows(AssetTooLargeException.class,
				() -> processor.process("image/png", big));
	}

	@Test
	void rejectsPngDimensionsWhosePixelCountOverflowsLong() {
		byte[] oversized = ImageFixtures.pngWithMetadata(1);
		byte[] fourBillion = {(byte) 0xEE, 0x6B, 0x28, 0x00};
		System.arraycopy(fourBillion, 0, oversized, 16, 4);
		System.arraycopy(fourBillion, 0, oversized, 20, 4);

		assertThrows(AssetTooLargeException.class,
				() -> processor.process("image/png", oversized));
	}

	@Test
	void acceptsImagesAtTheLimit() {
		byte[] ok = ImageFixtures.image("png", 100, 100); // exactly 10,000

		assertThat(processor.process("image/png", ok)).isNotEmpty();
	}

	@Test
	void refusesContentTypesItDoesNotHandle() {
		assertThrows(IllegalArgumentException.class,
				() -> processor.process("video/mp4", new byte[10]));
	}
}
