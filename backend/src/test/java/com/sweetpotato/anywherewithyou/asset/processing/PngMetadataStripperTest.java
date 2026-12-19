package com.sweetpotato.anywherewithyou.asset.processing;

import static com.sweetpotato.anywherewithyou.asset.processing.ImageFixtures.contains;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

class PngMetadataStripperTest {
	@Test
	void removesTextTimeExifAndTrailingData() {
		byte[] original = ImageFixtures.pngWithMetadata(3);
		assertThat(contains(original, "secret")).isTrue();

		byte[] stripped = PngMetadataStripper.strip(original);

		assertThat(contains(stripped, "secret")).isFalse();
		assertThat(contains(stripped, "tEXt")).isFalse();
		assertThat(contains(stripped, "tIME")).isFalse();
	}

	@Test
	void keepsOrientationInAValidMinimalExifChunk() {
		byte[] stripped =
				PngMetadataStripper.strip(ImageFixtures.pngWithMetadata(3));

		assertThat(ImageFixtures.pngOrientation(stripped)).isEqualTo(3);
	}

	@Test
	void writesNoExifChunkWhenOrientationIsNormal() {
		byte[] stripped =
				PngMetadataStripper.strip(ImageFixtures.pngWithMetadata(1));

		assertThat(contains(stripped, "eXIf")).isFalse();
	}

	@Test
	void stillDecodesToTheSamePixels() {
		BufferedImage expected =
				ImageFixtures.decode(ImageFixtures.image("png", 40, 30));

		BufferedImage actual = ImageFixtures
				.decode(PngMetadataStripper.strip(ImageFixtures.pngWithMetadata(6)));

		assertThat(actual.getWidth()).isEqualTo(40);
		assertThat(actual.getHeight()).isEqualTo(30);
		for (int y = 0; y < 30; y++) {
			for (int x = 0; x < 40; x++) {
				assertThat(actual.getRGB(x, y)).isEqualTo(expected.getRGB(x, y));
			}
		}
	}

	@Test
	void rejectsTruncatedAndNonPngInput() {
		byte[] small = ImageFixtures.image("png", 10, 10);
		byte[] truncated = Arrays.copyOf(small, 40);

		assertThrows(InvalidAssetException.class,
				() -> PngMetadataStripper.strip(truncated));
		assertThrows(InvalidAssetException.class,
				() -> PngMetadataStripper.strip(new byte[100]));
	}
}
