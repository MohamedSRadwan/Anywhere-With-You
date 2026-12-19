package com.sweetpotato.anywherewithyou.asset.processing;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class ExifOrientationTest {
	@Test
	void readsLittleEndianOrientation() {
		byte[] tiff = ImageFixtures.exifTiff(6, "x");

		assertThat(ExifOrientation.read(tiff, 0, tiff.length)).isEqualTo(6);
	}

	@Test
	void readsBigEndianOrientationAtAnOffset() {
		byte[] tiff = ExifOrientation.buildTiff(3);
		byte[] padded = ImageFixtures.concat(new byte[5], tiff);

		assertThat(ExifOrientation.read(padded, 5, padded.length)).isEqualTo(3);
	}

	@Test
	void builtTiffRoundTripsEveryOrientation() {
		for (int orientation = 1; orientation <= 8; orientation++) {
			byte[] tiff = ExifOrientation.buildTiff(orientation);

			assertThat(tiff).hasSize(26);
			assertThat(ExifOrientation.read(tiff, 0, tiff.length))
					.isEqualTo(orientation);
		}
	}

	@Test
	void fallsBackToNormalForMissingOrMalformedData() {
		assertThat(ExifOrientation.read(new byte[0], 0, 0)).isEqualTo(1);
		assertThat(ExifOrientation.read(new byte[8], 0, 8)).isEqualTo(1);
		byte[] tiff = ExifOrientation.buildTiff(6);
		assertThat(ExifOrientation.read(tiff, 0, 12)).isEqualTo(1);
		tiff[19] = 9; // out-of-range orientation value
		assertThat(ExifOrientation.read(tiff, 0, tiff.length)).isEqualTo(1);
	}
}
