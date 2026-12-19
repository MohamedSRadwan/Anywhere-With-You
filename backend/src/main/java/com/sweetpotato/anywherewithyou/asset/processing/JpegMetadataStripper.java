package com.sweetpotato.anywherewithyou.asset.processing;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

final class JpegMetadataStripper {
	private static final byte[] EXIF_PREFIX = {'E', 'x', 'i', 'f', 0, 0};
	private static final byte[] ICC_PREFIX =
			"ICC_PROFILE\0".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
	private static final byte[] ADOBE_PREFIX =
			"Adobe".getBytes(java.nio.charset.StandardCharsets.US_ASCII);

	private JpegMetadataStripper() {}

	static byte[] strip(byte[] data) {
		if (data.length < 4 || (data[0] & 0xFF) != 0xFF
				|| (data[1] & 0xFF) != 0xD8) {
			throw corrupt();
		}
		List<byte[]> kept = new ArrayList<>();
		int orientation = ExifOrientation.NORMAL;
		int pos = 2;
		int scanStart = -1;

		while (scanStart < 0) {
			pos = skipFillBytes(data, pos);
			int marker = data[pos + 1] & 0xFF;
			if (marker == 0xD9) {
				throw corrupt();
			}
			if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD7)) {
				pos += 2;
				continue;
			}
			int length = segmentLength(data, pos);
			if (marker == 0xDA) {
				scanStart = pos;
				break;
			}
			int payload = pos + 4;
			int payloadEnd = pos + 2 + length;
			if (marker == 0xE1
					&& startsWith(data, payload, payloadEnd, EXIF_PREFIX)) {
				int tiff = payload + EXIF_PREFIX.length;
				if (orientation == ExifOrientation.NORMAL) {
					orientation = ExifOrientation.read(data, tiff, payloadEnd);
				}
			} else if (keep(data, marker, payload, payloadEnd)) {
				byte[] segment = new byte[2 + length];
				System.arraycopy(data, pos, segment, 0, segment.length);
				kept.add(segment);
			}
			pos = payloadEnd;
		}

		int end = findEndOfImage(data, scanStart);

		ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
		out.write(0xFF);
		out.write(0xD8);
		boolean exifWritten = orientation == ExifOrientation.NORMAL;
		for (int i = 0; i < kept.size(); i++) {
			byte[] segment = kept.get(i);
			if (!exifWritten && !(i == 0 && (segment[1] & 0xFF) == 0xE0)) {
				writeExif(out, orientation);
				exifWritten = true;
			}
			out.write(segment, 0, segment.length);
		}
		if (!exifWritten) {
			writeExif(out, orientation);
		}
		out.write(data, scanStart, end - scanStart);
		return out.toByteArray();
	}

	private static boolean keep(byte[] data, int marker, int payload,
			int payloadEnd) {
		return switch (marker) {
			case 0xE1, 0xFE -> false;
			case 0xE2 -> startsWith(data, payload, payloadEnd, ICC_PREFIX);
			case 0xEE -> startsWith(data, payload, payloadEnd, ADOBE_PREFIX);
			default -> !(marker >= 0xE3 && marker <= 0xEF);
		};
	}

	private static void writeExif(ByteArrayOutputStream out, int orientation) {
		byte[] tiff = ExifOrientation.buildTiff(orientation);
		int length = 2 + EXIF_PREFIX.length + tiff.length;
		out.write(0xFF);
		out.write(0xE1);
		out.write(length >> 8);
		out.write(length);
		out.write(EXIF_PREFIX, 0, EXIF_PREFIX.length);
		out.write(tiff, 0, tiff.length);
	}

	/** Walks the entropy-coded data and any later scans up to the EOI marker. */
	private static int findEndOfImage(byte[] data, int scanStart) {
		int i = scanStart + 2 + segmentLength(data, scanStart);
		while (i + 1 < data.length) {
			if ((data[i] & 0xFF) != 0xFF) {
				i++;
				continue;
			}
			int marker = data[i + 1] & 0xFF;
			if (marker == 0xFF) {
				i++;
			} else if (marker == 0x00 || (marker >= 0xD0 && marker <= 0xD7)) {
				i += 2;
			} else if (marker == 0xD9) {
				return i + 2;
			} else {
				i += 2 + segmentLength(data, i);
			}
		}
		throw corrupt();
	}

	private static int skipFillBytes(byte[] data, int pos) {
		if (pos + 1 >= data.length || (data[pos] & 0xFF) != 0xFF) {
			throw corrupt();
		}
		while (pos + 2 < data.length && (data[pos + 1] & 0xFF) == 0xFF) {
			pos++;
		}
		if (pos + 1 >= data.length) {
			throw corrupt();
		}
		return pos;
	}

	/**
	 * Length field of the segment at {@code pos}, validated against the input.
	 */
	private static int segmentLength(byte[] data, int pos) {
		if (pos + 4 > data.length) {
			throw corrupt();
		}
		int length = ((data[pos + 2] & 0xFF) << 8) | (data[pos + 3] & 0xFF);
		if (length < 2 || pos + 2 + length > data.length) {
			throw corrupt();
		}
		return length;
	}

	private static boolean startsWith(byte[] data, int from, int to,
			byte[] prefix) {
		if (to - from < prefix.length) {
			return false;
		}
		for (int i = 0; i < prefix.length; i++) {
			if (data[from + i] != prefix[i]) {
				return false;
			}
		}
		return true;
	}

	private static InvalidAssetException corrupt() {
		return new InvalidAssetException("The image appears to be corrupt.");
	}
}
