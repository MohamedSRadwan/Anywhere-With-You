package com.sweetpotato.anywherewithyou.asset.service;

import java.util.Optional;
import com.sweetpotato.anywherewithyou.asset.model.ImageFormat;

public final class ImageSniffer {
	public static final int HEADER_LENGTH = 12;

	private static final byte[] PNG =
			{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
	private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
	private static final byte[] GIF87 = {'G', 'I', 'F', '8', '7', 'a'};
	private static final byte[] GIF89 = {'G', 'I', 'F', '8', '9', 'a'};
	private static final byte[] RIFF = {'R', 'I', 'F', 'F'};
	private static final byte[] WEBP = {'W', 'E', 'B', 'P'};

	private ImageSniffer() {}

	public static Optional<ImageFormat> detect(byte[] header) {
		if (startsWith(header, 0, PNG)) {
			return Optional.of(ImageFormat.PNG);
		}
		if (startsWith(header, 0, JPEG)) {
			return Optional.of(ImageFormat.JPEG);
		}
		if (startsWith(header, 0, GIF87) || startsWith(header, 0, GIF89)) {
			return Optional.of(ImageFormat.GIF);
		}
		if (startsWith(header, 0, RIFF) && startsWith(header, 8, WEBP)) {
			return Optional.of(ImageFormat.WEBP);
		}
		return Optional.empty();
	}

	private static boolean startsWith(byte[] data, int offset, byte[] prefix) {
		if (data.length < offset + prefix.length) {
			return false;
		}
		for (int i = 0; i < prefix.length; i++) {
			if (data[offset + i] != prefix[i]) {
				return false;
			}
		}
		return true;
	}
}
