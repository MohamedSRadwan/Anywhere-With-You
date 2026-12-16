package com.sweetpotato.anywherewithyou.asset.processing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;
import com.sweetpotato.anywherewithyou.asset.model.ImageFormat;

class ImageDimensionsTest {
	@Test
	void readsJpegPngAndGif() {
		assertThat(ImageDimensions.read(ImageFormat.JPEG,
				ImageFixtures.image("jpg", 64, 48)))
						.isEqualTo(new ImageDimensions.Size(64, 48));
		assertThat(ImageDimensions.read(ImageFormat.PNG,
				ImageFixtures.image("png", 40, 30)))
						.isEqualTo(new ImageDimensions.Size(40, 30));
		assertThat(ImageDimensions.read(ImageFormat.GIF,
				ImageFixtures.image("gif", 33, 21)))
						.isEqualTo(new ImageDimensions.Size(33, 21));
	}

	@Test
	void readsAllThreeWebpVariants() {
		assertThat(ImageDimensions.read(ImageFormat.WEBP,
				ImageFixtures.webpWithMetadata(1)))
						.isEqualTo(new ImageDimensions.Size(123, 77));

		byte[] vp8l = ImageFixtures.concat(new byte[] {0x2F},
				ImageFixtures.le32(199 | (99L << 14)), new byte[] {0, 0, 0});
		byte[] lossless = ImageFixtures.concat(ImageFixtures.ascii("RIFF"),
				ImageFixtures.le32(4 + 8 + vp8l.length), ImageFixtures.ascii("WEBP"),
				ImageFixtures.webpChunk("VP8L", vp8l));
		assertThat(ImageDimensions.read(ImageFormat.WEBP, lossless))
				.isEqualTo(new ImageDimensions.Size(200, 100));

		byte[] vp8 =
				ImageFixtures.concat(
						new byte[] {0, 0, 0, (byte) 0x9D, 0x01, 0x2A, (byte) 320,
								(byte) (320 >> 8), (byte) 240, (byte) (240 >> 8)},
						new byte[10]);
		byte[] lossy = ImageFixtures.concat(ImageFixtures.ascii("RIFF"),
				ImageFixtures.le32(4 + 8 + vp8.length), ImageFixtures.ascii("WEBP"),
				ImageFixtures.webpChunk("VP8 ", vp8));
		assertThat(ImageDimensions.read(ImageFormat.WEBP, lossy))
				.isEqualTo(new ImageDimensions.Size(320, 240));
	}

	@Test
	void reportsHugeDimensionsFromTheHeaderAlone() {
		byte[] png = ImageFixtures.pngWithMetadata(1);
		byte[] hundredThousand = {0, 1, (byte) 0x86, (byte) 0xA0};
		System.arraycopy(hundredThousand, 0, png, 16, 4);
		System.arraycopy(hundredThousand, 0, png, 20, 4);

		assertThat(ImageDimensions.read(ImageFormat.PNG, png).pixels())
				.isEqualTo(10_000_000_000L);
	}

	@Test
	void rejectsShortOrMalformedHeaders() {
		for (ImageFormat format : ImageFormat.values()) {
			assertThrows(InvalidAssetException.class,
					() -> ImageDimensions.read(format, new byte[10]));
		}
	}
}
