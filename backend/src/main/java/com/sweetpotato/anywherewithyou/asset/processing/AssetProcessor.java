package com.sweetpotato.anywherewithyou.asset.processing;

public interface AssetProcessor {
	boolean supports(String contentType);

	byte[] process(String contentType, byte[] data);
}
