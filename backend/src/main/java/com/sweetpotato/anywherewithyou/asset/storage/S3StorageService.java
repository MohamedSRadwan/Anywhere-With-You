package com.sweetpotato.anywherewithyou.asset.storage;

import java.io.InputStream;
import java.time.Duration;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.asset.config.StorageProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetStorageException;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.MetadataDirective;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@RequiredArgsConstructor
@Service
public class S3StorageService implements StorageService {
	static final String PUBLIC_CACHE_CONTROL =
			"public, max-age=31536000, immutable";
	static final String PRIVATE_CACHE_CONTROL = "private, max-age=3600";

	private final S3Client s3Client;
	private final S3Presigner presigner;
	private final StorageProperties properties;

	@Override
	public void put(AssetAccess access, String key, InputStream content,
			long size, String contentType) {
		PutObjectRequest request = PutObjectRequest.builder()
				.bucket(bucketFor(access)).key(key).contentType(contentType)
				.cacheControl(cacheControlFor(access)).build();

		try {
			s3Client.putObject(request, RequestBody.fromInputStream(content, size));
		} catch (SdkException exception) {
			throw failure("store", key, exception);
		}
	}

	@Override
	public void delete(AssetAccess access, String key) {
		DeleteObjectRequest request = DeleteObjectRequest.builder()
				.bucket(bucketFor(access)).key(key).build();

		try {
			s3Client.deleteObject(request);
		} catch (SdkException exception) {
			throw failure("delete", key, exception);
		}
	}

	@Override
	public void publish(String key) {
		try {
			if (exists(properties.publicBucket(), key)) {
				return;
			}

			String contentType = s3Client
					.headObject(HeadObjectRequest.builder()
							.bucket(properties.privateBucket()).key(key).build())
					.contentType();

			s3Client.copyObject(CopyObjectRequest.builder()
					.sourceBucket(properties.privateBucket()).sourceKey(key)
					.destinationBucket(properties.publicBucket()).destinationKey(key)
					.metadataDirective(MetadataDirective.REPLACE).contentType(contentType)
					.cacheControl(PUBLIC_CACHE_CONTROL).build());
		} catch (SdkException exception) {
			throw failure("publish", key, exception);
		}
	}

	@Override
	public String publicUrl(String key) {
		String base = properties.publicBaseUrl();
		if (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}

		return base + "/" + key;
	}

	@Override
	public String presignedUrl(String key, Duration validFor) {
		GetObjectPresignRequest request = GetObjectPresignRequest
				.builder().signatureDuration(validFor).getObjectRequest(GetObjectRequest
						.builder().bucket(properties.privateBucket()).key(key).build())
				.build();

		try {
			return presigner.presignGetObject(request).url().toString();
		} catch (SdkException exception) {
			throw failure("sign", key, exception);
		}
	}

	private boolean exists(String bucket, String key) {
		try {
			HeadObjectRequest request =
					HeadObjectRequest.builder().bucket(bucket).key(key).build();

			s3Client.headObject(request);
			return true;
		} catch (NoSuchKeyException exception) {
			return false;
		}
	}

	private String bucketFor(AssetAccess access) {
		return access == AssetAccess.PUBLIC ? properties.publicBucket()
				: properties.privateBucket();
	}

	private static String cacheControlFor(AssetAccess access) {
		return access == AssetAccess.PUBLIC ? PUBLIC_CACHE_CONTROL
				: PRIVATE_CACHE_CONTROL;
	}

	private static AssetStorageException failure(String action, String key,
			SdkException cause) {
		return new AssetStorageException("Failed to " + action + " object " + key,
				cause);
	}
}
