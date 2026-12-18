package com.sweetpotato.anywherewithyou.asset.processing;

import java.nio.charset.StandardCharsets;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;
import com.sweetpotato.anywherewithyou.asset.model.ImageFormat;

final class ImageDimensions {
	record Size(long width, long height) {
		long pixels() {
			return Math.multiplyExact(width, height);
		}
	}

	private ImageDimensions() {}

	static Size read(ImageFormat format, byte[] data) {
		Size size = switch (format) {
			case PNG -> png(data);
			case GIF -> gif(data);
			case JPEG -> jpeg(data);
			case WEBP -> webp(data);
		};
		if (size.width() <= 0 || size.height() <= 0) {
			throw corrupt();
		}
		return size;
	}

	private static Size png(byte[] data) {
		if (data.length < 24 || !ascii(data, 12, "IHDR")) {
			throw corrupt();
		}
		return new Size(ExifOrientation.u32(data, 16, false),
				ExifOrientation.u32(data, 20, false));
	}

	private static Size gif(byte[] data) {
		if (data.length < 10) {
			throw corrupt();
		}
		return new Size(ExifOrientation.u16(data, 6, true),
				ExifOrientation.u16(data, 8, true));
	}

	private static Size jpeg(byte[] data) {
		int pos = 2;
		while (pos + 4 <= data.length) {
			if ((data[pos] & 0xFF) != 0xFF) {
				throw corrupt();
			}
			int marker = data[pos + 1] & 0xFF;
			if (marker == 0xFF) {
				pos++;
				continue;
			}
			if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
				pos += 2;
				continue;
			}
			if (marker == 0xD9 || marker == 0xDA) {
				break;
			}
			int length = ((data[pos + 2] & 0xFF) << 8) | (data[pos + 3] & 0xFF);
			boolean startOfFrame = marker >= 0xC0 && marker <= 0xCF && marker != 0xC4
					&& marker != 0xC8 && marker != 0xCC;
			if (startOfFrame) {
				if (length < 8 || pos + 9 > data.length) {
					throw corrupt();
				}
				return new Size(ExifOrientation.u16(data, pos + 7, false),
						ExifOrientation.u16(data, pos + 5, false));
			}
			if (length < 2) {
				throw corrupt();
			}
			pos += 2 + length;
		}
		throw corrupt();
	}

	private static Size webp(byte[] data) {
		if (data.length < 25) {
			throw corrupt();
		}
		if (ascii(data, 12, "VP8L") && data[20] == 0x2F) {
			long bits = ExifOrientation.u32(data, 21, true);
			return new Size((bits & 0x3FFF) + 1, ((bits >> 14) & 0x3FFF) + 1);
		}
		if (data.length < 30) {
			throw corrupt();
		}
		if (ascii(data, 12, "VP8X")) {
			return new Size(1 + u24(data, 24), 1 + u24(data, 27));
		}
		if (ascii(data, 12, "VP8 ")) {
			boolean startCode =
					(data[23] & 0xFF) == 0x9D && data[24] == 0x01 && data[25] == 0x2A;
			if (!startCode) {
				throw corrupt();
			}
			return new Size(ExifOrientation.u16(data, 26, true) & 0x3FFF,
					ExifOrientation.u16(data, 28, true) & 0x3FFF);
		}
		throw corrupt();
	}

	private static long u24(byte[] data, int at) {
		return (data[at] & 0xFF) | ((data[at + 1] & 0xFF) << 8)
				| ((data[at + 2] & 0xFF) << 16);
	}

	private static boolean ascii(byte[] data, int at, String text) {
		byte[] expected = text.getBytes(StandardCharsets.US_ASCII);
		for (int i = 0; i < expected.length; i++) {
			if (data[at + i] != expected[i]) {
				return false;
			}
		}
		return true;
	}

	private static InvalidAssetException corrupt() {
		return new InvalidAssetException("The image appears to be corrupt.");
	}
}
