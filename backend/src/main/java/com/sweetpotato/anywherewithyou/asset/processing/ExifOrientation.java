package com.sweetpotato.anywherewithyou.asset.processing;

final class ExifOrientation {
	static final int NORMAL = 1;
	private static final int TAG_ORIENTATION = 0x0112;
	private static final int TYPE_SHORT = 3;

	private ExifOrientation() {}

	static int read(byte[] data, int start, int end) {
		if (start < 0 || end > data.length || end - start < 8) {
			return NORMAL;
		}
		boolean littleEndian;
		if (data[start] == 'I' && data[start + 1] == 'I') {
			littleEndian = true;
		} else if (data[start] == 'M' && data[start + 1] == 'M') {
			littleEndian = false;
		} else {
			return NORMAL;
		}
		if (u16(data, start + 2, littleEndian) != 42) {
			return NORMAL;
		}
		long ifdOffset = u32(data, start + 4, littleEndian);
		long ifd = start + ifdOffset;
		if (ifdOffset < 8 || ifd + 2 > end) {
			return NORMAL;
		}
		int entries = u16(data, (int) ifd, littleEndian);
		for (int i = 0; i < entries; i++) {
			long entry = ifd + 2 + 12L * i;
			if (entry + 12 > end) {
				return NORMAL;
			}
			int at = (int) entry;
			if (u16(data, at, littleEndian) == TAG_ORIENTATION
					&& u16(data, at + 2, littleEndian) == TYPE_SHORT
					&& u32(data, at + 4, littleEndian) == 1) {
				int value = u16(data, at + 8, littleEndian);
				return value >= 1 && value <= 8 ? value : NORMAL;
			}
		}
		return NORMAL;
	}

	static byte[] buildTiff(int orientation) {
		return new byte[] {'M', 'M', 0, 42, 0, 0, 0, 8, 0, 1, 0x01, 0x12, 0,
				TYPE_SHORT, 0, 0, 0, 1, (byte) (orientation >> 8), (byte) orientation,
				0, 0, 0, 0, 0, 0};
	}

	static int u16(byte[] data, int at, boolean littleEndian) {
		int a = data[at] & 0xFF;
		int b = data[at + 1] & 0xFF;
		return littleEndian ? (b << 8) | a : (a << 8) | b;
	}

	static long u32(byte[] data, int at, boolean littleEndian) {
		long value = 0;
		for (int i = 0; i < 4; i++) {
			int b = data[at + (littleEndian ? 3 - i : i)] & 0xFF;
			value = (value << 8) | b;
		}
		return value;
	}
}
