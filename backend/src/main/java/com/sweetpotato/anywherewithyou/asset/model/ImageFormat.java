package com.sweetpotato.anywherewithyou.asset.model;

import java.util.Arrays;
import java.util.Optional;

public enum ImageFormat {
	PNG("image/png", "png"), JPEG("image/jpeg", "jpg"), GIF("image/gif",
			"gif"), WEBP("image/webp", "webp");

	private final String contentType;
	private final String extension;

	ImageFormat(String contentType, String extension) {
		this.contentType = contentType;
		this.extension = extension;
	}

	public String contentType() {
		return contentType;
	}

	public String extension() {
		return extension;
	}

	public static Optional<ImageFormat> fromContentType(String contentType) {
		return Arrays.stream(values())
				.filter(format -> format.contentType.equals(contentType)).findFirst();
	}
}
