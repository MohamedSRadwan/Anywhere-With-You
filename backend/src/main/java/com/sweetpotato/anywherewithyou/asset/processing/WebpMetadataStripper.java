package com.sweetpotato.anywherewithyou.asset.processing;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

final class WebpMetadataStripper {
	private static final int FLAG_EXIF = 0x08;
	private static final int FLAG_XMP = 0x04;
	private static final byte[] EXIF_PREFIX = {'E', 'x', 'i', 'f', 0, 0};

	private WebpMetadataStripper() {}

	static byte[] strip(byte[] data) {
		if (data.length < 12 || !tagAt(data, 0, "RIFF")
				|| !tagAt(data, 8, "WEBP")) {
			throw corrupt();
		}
		long declared = ExifOrientation.u32(data, 4, true) + 8;
		if (declared > data.length) {
			throw corrupt();
		}
		int limit = (int) declared;

		List<byte[]> chunks = new ArrayList<>();
		int orientation = ExifOrientation.NORMAL;
		byte[] vp8x = null;
		int pos = 12;

		while (pos + 8 <= limit) {
			long size = ExifOrientation.u32(data, pos + 4, true);
			if (size > limit - pos - 8L) {
				throw corrupt();
			}
			int dataStart = pos + 8;
			int dataEnd = dataStart + (int) size;
			if (tagAt(data, pos, "EXIF")) {
				int tiff =
						dataStart + (startsWith(data, dataStart, dataEnd, EXIF_PREFIX)
								? EXIF_PREFIX.length
								: 0);
				orientation = ExifOrientation.read(data, tiff, dataEnd);
			} else if (!tagAt(data, pos, "XMP ")) {
				byte[] chunk = new byte[8 + (int) size + (int) (size & 1)];
				System.arraycopy(data, pos, chunk, 0, 8 + (int) size);
				if (tagAt(data, pos, "VP8X")) {
					if (size < 10) {
						throw corrupt();
					}
					chunk[8] &= (byte) ~(FLAG_EXIF | FLAG_XMP);
					vp8x = chunk;
				}
				chunks.add(chunk);
			}
			pos = dataEnd + (int) (size & 1);
		}
		if (chunks.isEmpty()) {
			throw corrupt();
		}

		if (orientation != ExifOrientation.NORMAL && vp8x != null) {
			vp8x[8] |= FLAG_EXIF;
			chunks.add(exifChunk(orientation));
		}

		int payload = 4;
		for (byte[] chunk : chunks) {
			payload += chunk.length;
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream(payload + 8);
		out.write(
				new byte[] {'R', 'I', 'F', 'F', (byte) payload, (byte) (payload >> 8),
						(byte) (payload >> 16), (byte) (payload >> 24), 'W', 'E', 'B', 'P'},
				0, 12);
		for (byte[] chunk : chunks) {
			out.write(chunk, 0, chunk.length);
		}
		return out.toByteArray();
	}

	private static byte[] exifChunk(int orientation) {
		byte[] tiff = ExifOrientation.buildTiff(orientation);
		byte[] chunk = new byte[8 + tiff.length];
		System.arraycopy("EXIF".getBytes(StandardCharsets.US_ASCII), 0, chunk, 0,
				4);
		chunk[4] = (byte) tiff.length;
		System.arraycopy(tiff, 0, chunk, 8, tiff.length);
		return chunk;
	}

	private static boolean tagAt(byte[] data, int at, String tag) {
		for (int i = 0; i < 4; i++) {
			if (data[at + i] != tag.charAt(i)) {
				return false;
			}
		}
		return true;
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
