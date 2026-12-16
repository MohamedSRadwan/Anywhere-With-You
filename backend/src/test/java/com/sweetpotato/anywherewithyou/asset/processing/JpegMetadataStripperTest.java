package com.sweetpotato.anywherewithyou.asset.processing;

import static com.sweetpotato.anywherewithyou.asset.processing.ImageFixtures.contains;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

class JpegMetadataStripperTest {
	@Test
	void removesLocationAndOtherPrivateMetadata() {
		byte[] original = ImageFixtures.jpegWithMetadata(6);
		assertThat(contains(original, "secret")).isTrue();

		byte[] stripped = JpegMetadataStripper.strip(original);

		assertThat(contains(stripped, "secret")).isFalse();
		assertThat(contains(stripped, "GPS")).isFalse();
		assertThat(contains(stripped, "TRAILING")).isFalse();
		assertThat(contains(stripped, "MPF")).isFalse();
	}

	@Test
	void keepsOrientationColourProfileAndJfif() {
		byte[] stripped =
				JpegMetadataStripper.strip(ImageFixtures.jpegWithMetadata(6));

		assertThat(ImageFixtures.jpegOrientation(stripped)).isEqualTo(6);
		assertThat(contains(stripped, "ICC_PROFILE")).isTrue();
		assertThat(contains(stripped, "JFIF")).isTrue();
		assertThat(stripped[2]).isEqualTo((byte) 0xFF);
		assertThat(stripped[3]).isEqualTo((byte) 0xE0);
	}

	@Test
	void endsAtTheEndOfImageMarker() {
		byte[] stripped =
				JpegMetadataStripper.strip(ImageFixtures.jpegWithMetadata(1));

		assertThat(stripped[stripped.length - 2]).isEqualTo((byte) 0xFF);
		assertThat(stripped[stripped.length - 1]).isEqualTo((byte) 0xD9);
	}

	@Test
	void doesNotReencodeThePixels() {
		BufferedImage expected =
				ImageFixtures.decode(ImageFixtures.image("jpg", 64, 48));

		BufferedImage actual = ImageFixtures
				.decode(JpegMetadataStripper.strip(ImageFixtures.jpegWithMetadata(8)));

		assertThat(actual.getWidth()).isEqualTo(64);
		assertThat(actual.getHeight()).isEqualTo(48);
		for (int y = 0; y < 48; y++) {
			for (int x = 0; x < 64; x++) {
				assertThat(actual.getRGB(x, y)).isEqualTo(expected.getRGB(x, y));
			}
		}
	}

	@Test
	void writesNoExifSegmentWhenOrientationIsNormal() {
		byte[] stripped =
				JpegMetadataStripper.strip(ImageFixtures.jpegWithMetadata(1));

		assertThat(contains(stripped, "Exif")).isFalse();
	}

	@Test
	void leavesACleanFileUnchanged() {
		byte[] clean = ImageFixtures.image("jpg", 20, 20);

		assertThat(JpegMetadataStripper.strip(clean)).isEqualTo(clean);
	}

	@Test
	void rejectsTruncatedAndNonJpegInput() {
		byte[] clean = ImageFixtures.image("jpg", 20, 20);
		byte[] truncated = Arrays.copyOf(clean, clean.length - 10);

		assertThrows(InvalidAssetException.class,
				() -> JpegMetadataStripper.strip(truncated));
		assertThrows(InvalidAssetException.class,
				() -> JpegMetadataStripper.strip(new byte[] {1, 2, 3, 4, 5}));
		assertThrows(InvalidAssetException.class, () -> JpegMetadataStripper
				.strip(new byte[] {(byte) 0xFF, (byte) 0xD8}));
	}
}
