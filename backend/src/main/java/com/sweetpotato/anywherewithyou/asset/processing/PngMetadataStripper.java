package com.sweetpotato.anywherewithyou.asset.processing;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.zip.CRC32;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;

final class PngMetadataStripper {
	private static final byte[] SIGNATURE =
			{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
	private static final Set<String> KEEP =
			Set.of("IHDR", "PLTE", "IDAT", "IEND", "tRNS", "gAMA", "cHRM", "sRGB",
					"iCCP", "sBIT", "bKGD", "hIST", "pHYs", "acTL", "fcTL", "fdAT");

	private PngMetadataStripper() {}

	static byte[] strip(byte[] data) {
		if (data.length < SIGNATURE.length + 12) {
			throw corrupt();
		}
		for (int i = 0; i < SIGNATURE.length; i++) {
			if (data[i] != SIGNATURE[i]) {
				throw corrupt();
			}
		}

		List<byte[]> chunks = new ArrayList<>();
		int orientation = ExifOrientation.NORMAL;
		boolean sawEnd = false;
		int pos = SIGNATURE.length;

		while (!sawEnd) {
			if (pos + 12 > data.length) {
				throw corrupt();
			}
			long length = ExifOrientation.u32(data, pos, false);
			if (length > data.length - pos - 12L) {
				throw corrupt();
			}
			int total = 12 + (int) length;
			String type = new String(data, pos + 4, 4, StandardCharsets.ISO_8859_1);
			if (chunks.isEmpty() && !type.equals("IHDR")) {
				throw corrupt();
			}
			if (type.equals("eXIf")) {
				orientation =
						ExifOrientation.read(data, pos + 8, pos + 8 + (int) length);
			} else if (KEEP.contains(type)) {
				byte[] chunk = new byte[total];
				System.arraycopy(data, pos, chunk, 0, total);
				chunks.add(chunk);
			}
			sawEnd = type.equals("IEND");
			pos += total;
		}

		ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
		out.write(SIGNATURE, 0, SIGNATURE.length);
		out.write(chunks.get(0), 0, chunks.get(0).length);
		if (orientation != ExifOrientation.NORMAL) {
			byte[] exif = exifChunk(orientation);
			out.write(exif, 0, exif.length);
		}
		for (int i = 1; i < chunks.size(); i++) {
			out.write(chunks.get(i), 0, chunks.get(i).length);
		}
		return out.toByteArray();
	}

	private static byte[] exifChunk(int orientation) {
		byte[] tiff = ExifOrientation.buildTiff(orientation);
		byte[] chunk = new byte[12 + tiff.length];
		chunk[2] = 0;
		chunk[3] = (byte) tiff.length;
		System.arraycopy("eXIf".getBytes(StandardCharsets.ISO_8859_1), 0, chunk, 4,
				4);
		System.arraycopy(tiff, 0, chunk, 8, tiff.length);
		CRC32 crc = new CRC32();
		crc.update(chunk, 4, 4 + tiff.length);
		long value = crc.getValue();
		int at = 8 + tiff.length;
		chunk[at] = (byte) (value >> 24);
		chunk[at + 1] = (byte) (value >> 16);
		chunk[at + 2] = (byte) (value >> 8);
		chunk[at + 3] = (byte) value;
		return chunk;
	}

	private static InvalidAssetException corrupt() {
		return new InvalidAssetException("The image appears to be corrupt.");
	}
}
