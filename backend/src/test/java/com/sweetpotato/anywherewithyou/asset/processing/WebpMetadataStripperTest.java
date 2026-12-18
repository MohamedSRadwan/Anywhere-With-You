package com.sweetpotato.anywherewithyou.asset.processing;

import static com.sweetpotato.anywherewithyou.asset.processing.ImageFixtures.contains;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

class WebpMetadataStripperTest {
	private static final int FLAGS_OFFSET = 20;

	@Test
	void removesExifAndXmpChunks() {
		byte[] original = ImageFixtures.webpWithMetadata(8);
		assertThat(contains(original, "secret")).isTrue();

		byte[] stripped = WebpMetadataStripper.strip(original);

		assertThat(contains(stripped, "secret")).isFalse();
		assertThat(contains(stripped, "XMP ")).isFalse();
	}

	@Test
	void keepsOrientationAndAdjustsHeaderFlags() {
		byte[] stripped =
				WebpMetadataStripper.strip(ImageFixtures.webpWithMetadata(8));

		int flags = stripped[FLAGS_OFFSET];
		assertThat(flags & 0x08).as("EXIF flag").isNotZero();
		assertThat(flags & 0x04).as("XMP flag").isZero();
		assertThat(flags & 0x20).as("ICC flag untouched").isNotZero();
		int exifAt =
				new String(stripped, StandardCharsets.ISO_8859_1).indexOf("EXIF");
		assertThat(ExifOrientation.read(stripped, exifAt + 8, exifAt + 8 + 26))
				.isEqualTo(8);
	}

	@Test
	void keepsTheContainerConsistent() {
		byte[] stripped =
				WebpMetadataStripper.strip(ImageFixtures.webpWithMetadata(8));

		assertThat(ExifOrientation.u32(stripped, 4, true))
				.isEqualTo(stripped.length - 8);
		assertThat(stripped.length % 2).isZero();
	}

	@Test
	void writesNoExifChunkOrFlagWhenOrientationIsNormal() {
		byte[] stripped =
				WebpMetadataStripper.strip(ImageFixtures.webpWithMetadata(1));

		assertThat(stripped[FLAGS_OFFSET] & 0x0C).isZero();
		assertThat(contains(stripped, "EXIF")).isFalse();
	}

	@Test
	void rejectsMalformedInput() {
		byte[] valid = ImageFixtures.webpWithMetadata(8);
		byte[] truncated = Arrays.copyOf(valid, 30);
		byte[] empty = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};

		assertThrows(InvalidAssetException.class,
				() -> WebpMetadataStripper.strip(truncated));
		assertThrows(InvalidAssetException.class,
				() -> WebpMetadataStripper.strip(empty));
		assertThrows(InvalidAssetException.class,
				() -> WebpMetadataStripper.strip(new byte[40]));
	}
}
