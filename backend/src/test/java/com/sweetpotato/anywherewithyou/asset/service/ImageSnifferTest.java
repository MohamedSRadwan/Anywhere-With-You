package com.sweetpotato.anywherewithyou.asset.service;

import static org.assertj.core.api.Assertions.assertThat;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.asset.model.ImageFormat;

class ImageSnifferTest {

	@Test
	void detectsPng() {
		byte[] header = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0,
				0, 0};
		assertThat(ImageSniffer.detect(header)).contains(ImageFormat.PNG);
	}

	@Test
	void detectsJpeg() {
		byte[] header = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0,
				0, 0, 0, 0, 0, 0};
		assertThat(ImageSniffer.detect(header)).contains(ImageFormat.JPEG);
	}

	@Test
	void detectsBothGifVersions() {
		assertThat(ImageSniffer.detect(ascii("GIF87a......")))
				.contains(ImageFormat.GIF);
		assertThat(ImageSniffer.detect(ascii("GIF89a......")))
				.contains(ImageFormat.GIF);
	}

	@Test
	void detectsWebp() {
		assertThat(ImageSniffer.detect(ascii("RIFF....WEBP")))
				.contains(ImageFormat.WEBP);
	}

	@Test
	void rejectsOtherRiffContainers() {
		assertThat(ImageSniffer.detect(ascii("RIFF....WAVE"))).isEmpty();
	}

	@Test
	void rejectsTextAndMarkup() {
		assertThat(ImageSniffer.detect(ascii("<svg xmlns=\"\">"))).isEmpty();
		assertThat(ImageSniffer.detect(ascii("hello world!"))).isEmpty();
	}

	@Test
	void rejectsTruncatedAndEmptyInput() {
		assertThat(ImageSniffer.detect(new byte[0])).isEmpty();
		assertThat(ImageSniffer.detect(new byte[] {(byte) 0xFF, (byte) 0xD8}))
				.isEmpty();
		assertThat(ImageSniffer.detect(ascii("RIFF....WEB"))).isEmpty();
	}

	private static byte[] ascii(String value) {
		return value.getBytes(StandardCharsets.US_ASCII);
	}
}
