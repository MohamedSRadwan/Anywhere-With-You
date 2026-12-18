package com.sweetpotato.anywherewithyou.asset.storage;

import java.io.InputStream;
import java.time.Duration;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;

public interface StorageService {
	void put(AssetAccess access, String key, InputStream content, long size,
			String contentType);

	void delete(AssetAccess access, String key);

	void publish(String key);

	String publicUrl(String key);

	String presignedUrl(String key, Duration validFor);
}
