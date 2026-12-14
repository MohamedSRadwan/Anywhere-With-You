package com.sweetpotato.anywherewithyou.asset.service;

import java.util.Optional;

public final class ContentSniffer {
	public static final int HEADER_LENGTH = ImageSniffer.HEADER_LENGTH;

	public record DetectedType(String contentType, String extension) {
	}

	private ContentSniffer() {}

	public static Optional<DetectedType> detect(byte[] header) {
		return ImageSniffer.detect(header).map(
				format -> new DetectedType(format.contentType(), format.extension()));
	}
}
