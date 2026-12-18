package com.sweetpotato.anywherewithyou.asset.service;

import static org.assertj.core.api.Assertions.assertThat;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ContentSnifferTest {

	@Test
	void describesADetectedImage() {
		byte[] header = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

		assertThat(ContentSniffer.detect(header)).contains(
				new ContentSniffer.DetectedType("image/png", "png"));
	}

	@Test
	void returnsNothingForUnknownContent() {
		assertThat(ContentSniffer.detect("%PDF-1.7......".getBytes(StandardCharsets.US_ASCII)))
				.isEmpty();
	}
}
