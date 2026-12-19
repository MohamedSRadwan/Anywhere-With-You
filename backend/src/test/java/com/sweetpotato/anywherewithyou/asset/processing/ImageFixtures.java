package com.sweetpotato.anywherewithyou.asset.processing;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;

final class ImageFixtures {
	static final String SECRET = "secret";

	private ImageFixtures() {}

	static byte[] image(String format, int width, int height) {
		BufferedImage image =
				new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				image.setRGB(x, y, (x * 7 << 16) | (y * 5 << 8) | ((x + y) & 0xFF));
			}
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try {
			ImageIO.write(image, format, out);
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
		return out.toByteArray();
	}

	static BufferedImage decode(byte[] data) {
		try {
			return ImageIO.read(new ByteArrayInputStream(data));
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	static boolean contains(byte[] data, String text) {
		byte[] needle = text.getBytes(StandardCharsets.ISO_8859_1);
		outer: for (int i = 0; i + needle.length <= data.length; i++) {
			for (int j = 0; j < needle.length; j++) {
				if (data[i + j] != needle[j]) {
					continue outer;
				}
			}
			return true;
		}
		return false;
	}

	static byte[] concat(byte[]... parts) {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		for (byte[] part : parts) {
			out.writeBytes(part);
		}
		return out.toByteArray();
	}

	static byte[] ascii(String text) {
		return text.getBytes(StandardCharsets.ISO_8859_1);
	}

	/** Little-endian TIFF block with an orientation tag and a text tag. */
	static byte[] exifTiff(int orientation, String text) {
		byte[] bytes = ascii(text);
		return concat(new byte[] {'I', 'I', 42, 0, 8, 0, 0, 0, 2, 0},
				new byte[] {0x0E, 0x01, 2, 0, (byte) bytes.length, 0, 0, 0, 38, 0, 0,
						0},
				new byte[] {0x12, 0x01, 3, 0, 1, 0, 0, 0, (byte) orientation, 0, 0, 0},
				new byte[] {0, 0, 0, 0}, bytes);
	}

	// JPEG

	static byte[] jpegWithMetadata(int orientation) {
		byte[] base = image("jpg", 64, 48);
		int jfifLength = ((base[4] & 0xFF) << 8) | (base[5] & 0xFF);
		int insertAt = 4 + jfifLength;
		byte[] exif = jpegSegment(0xE1, concat(ascii("Exif\0\0"),
				exifTiff(orientation, "GPS-LAT-31.2001N-" + SECRET)));
		byte[] xmp = jpegSegment(0xE1,
				ascii("http://ns.adobe.com/xap/1.0/\0<x:xmpmeta>" + SECRET + "-xmp"));
		byte[] iptc =
				jpegSegment(0xED, ascii("Photoshop 3.0\0" + SECRET + "-iptc"));
		byte[] comment = jpegSegment(0xFE, ascii(SECRET + "-comment"));
		byte[] icc = jpegSegment(0xE2,
				concat(ascii("ICC_PROFILE\0"), new byte[] {1, 1, 1, 1}));
		byte[] mpf = jpegSegment(0xE2, ascii("MPF\0" + SECRET + "-mpf"));
		return concat(Arrays.copyOfRange(base, 0, insertAt), exif, xmp, iptc,
				comment, icc, mpf, Arrays.copyOfRange(base, insertAt, base.length),
				ascii("TRAILING-" + SECRET));
	}

	static byte[] jpegSegment(int marker, byte[] payload) {
		int length = payload.length + 2;
		return concat(new byte[] {(byte) 0xFF, (byte) marker, (byte) (length >> 8),
				(byte) length}, payload);
	}

	/** Orientation stored in the first EXIF segment of a JPEG, or 1. */
	static int jpegOrientation(byte[] jpeg) {
		int pos = 2;
		while (pos + 4 < jpeg.length) {
			int marker = jpeg[pos + 1] & 0xFF;
			int length = ((jpeg[pos + 2] & 0xFF) << 8) | (jpeg[pos + 3] & 0xFF);
			if (marker == 0xE1 && jpeg[pos + 4] == 'E') {
				return ExifOrientation.read(jpeg, pos + 10, pos + 2 + length);
			}
			if (marker == 0xDA) {
				break;
			}
			pos += 2 + length;
		}
		return ExifOrientation.NORMAL;
	}

	// PNG

	static byte[] pngChunk(String type, byte[] data) {
		byte[] typeBytes = ascii(type);
		CRC32 crc = new CRC32();
		crc.update(typeBytes);
		crc.update(data);
		long checksum = crc.getValue();
		int length = data.length;
		return concat(
				new byte[] {(byte) (length >> 24), (byte) (length >> 16),
						(byte) (length >> 8), (byte) length},
				typeBytes, data, new byte[] {(byte) (checksum >> 24),
						(byte) (checksum >> 16), (byte) (checksum >> 8), (byte) checksum});
	}

	static byte[] pngWithMetadata(int orientation) {
		byte[] base = image("png", 40, 30);
		int afterIhdr = 8 + 12 + 13;
		return concat(Arrays.copyOfRange(base, 0, afterIhdr),
				pngChunk("tEXt", ascii("Comment\0" + SECRET + "-text")),
				pngChunk("tIME", new byte[7]),
				pngChunk("eXIf", exifTiff(orientation, SECRET + "-gps")),
				Arrays.copyOfRange(base, afterIhdr, base.length),
				ascii("TRAILING-" + SECRET));
	}

	/** Orientation from the eXIf chunk of a PNG, verifying its CRC; or 1. */
	static int pngOrientation(byte[] png) {
		int pos = 8;
		while (pos + 12 <= png.length) {
			int length = (int) ExifOrientation.u32(png, pos, false);
			String type = new String(png, pos + 4, 4, StandardCharsets.ISO_8859_1);
			if (type.equals("eXIf")) {
				CRC32 crc = new CRC32();
				crc.update(png, pos + 4, 4 + length);
				if (crc.getValue() != ExifOrientation.u32(png, pos + 8 + length,
						false)) {
					throw new AssertionError("eXIf chunk has a bad CRC");
				}
				return ExifOrientation.read(png, pos + 8, pos + 8 + length);
			}
			pos += 12 + length;
		}
		return ExifOrientation.NORMAL;
	}

	// WebP

	static byte[] le32(long value) {
		return new byte[] {(byte) value, (byte) (value >> 8), (byte) (value >> 16),
				(byte) (value >> 24)};
	}

	static byte[] webpChunk(String type, byte[] data) {
		return concat(ascii(type), le32(data.length), data,
				data.length % 2 == 1 ? new byte[] {0} : new byte[0]);
	}

	/** VP8X + VP8L (odd length, so padding is exercised) + the given chunks. */
	static byte[] webp(int flags, int width, int height, byte[]... extraChunks) {
		byte[] vp8x = new byte[10];
		vp8x[0] = (byte) flags;
		int w = width - 1;
		int h = height - 1;
		vp8x[4] = (byte) w;
		vp8x[5] = (byte) (w >> 8);
		vp8x[6] = (byte) (w >> 16);
		vp8x[7] = (byte) h;
		vp8x[8] = (byte) (h >> 8);
		vp8x[9] = (byte) (h >> 16);
		long bits = (width - 1) | ((long) (height - 1) << 14);
		byte[] vp8l =
				concat(new byte[] {0x2F}, le32(bits), new byte[] {1, 2, 3, 9});
		byte[] body = concat(webpChunk("VP8X", vp8x), webpChunk("VP8L", vp8l));
		for (byte[] chunk : extraChunks) {
			body = concat(body, chunk);
		}
		return concat(ascii("RIFF"), le32(4 + body.length), ascii("WEBP"), body);
	}

	static byte[] webpWithMetadata(int orientation) {
		return webp(0x08 | 0x04 | 0x20, 123, 77,
				webpChunk("EXIF", exifTiff(orientation, SECRET + "-gps")),
				webpChunk("XMP ", ascii(SECRET + "-xmp!")));
	}
}
