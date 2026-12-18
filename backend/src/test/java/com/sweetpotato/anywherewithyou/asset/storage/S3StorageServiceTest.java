package com.sweetpotato.anywherewithyou.asset.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.sweetpotato.anywherewithyou.asset.config.StorageProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetStorageException;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.MetadataDirective;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@ExtendWith(MockitoExtension.class)
class S3StorageServiceTest {
	@Mock
	private S3Client s3Client;
	@Mock
	private S3Presigner presigner;

	private S3StorageService service;

	@BeforeEach
	void setUp() {
		service = service("https://s3.test/public");
	}

	private S3StorageService service(String publicBaseUrl) {
		return new S3StorageService(s3Client, presigner,
				new StorageProperties("private-bucket", "public-bucket", publicBaseUrl,
						Duration.ofMinutes(30)));
	}

	@Test
	void putsPrivateObjectsInThePrivateBucketWithoutPublicCaching() {
		service.put(AssetAccess.PRIVATE, "assets/a.png",
				new ByteArrayInputStream(new byte[] {1, 2, 3}), 3, "image/png");

		ArgumentCaptor<PutObjectRequest> request =
				ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(s3Client).putObject(request.capture(), any(RequestBody.class));
		assertThat(request.getValue().bucket()).isEqualTo("private-bucket");
		assertThat(request.getValue().key()).isEqualTo("assets/a.png");
		assertThat(request.getValue().contentType()).isEqualTo("image/png");
		assertThat(request.getValue().cacheControl())
				.isEqualTo(S3StorageService.PRIVATE_CACHE_CONTROL);
	}

	@Test
	void putsPublicObjectsInThePublicBucketWithImmutableCaching() {
		service.put(AssetAccess.PUBLIC, "assets/a.png",
				new ByteArrayInputStream(new byte[] {1}), 1, "image/png");

		ArgumentCaptor<PutObjectRequest> request =
				ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(s3Client).putObject(request.capture(), any(RequestBody.class));
		assertThat(request.getValue().bucket()).isEqualTo("public-bucket");
		assertThat(request.getValue().cacheControl())
				.isEqualTo(S3StorageService.PUBLIC_CACHE_CONTROL);
	}

	@Test
	void deletesFromTheRequestedBucket() {
		service.delete(AssetAccess.PUBLIC, "assets/a.png");

		ArgumentCaptor<DeleteObjectRequest> request =
				ArgumentCaptor.forClass(DeleteObjectRequest.class);
		verify(s3Client).deleteObject(request.capture());
		assertThat(request.getValue().bucket()).isEqualTo("public-bucket");
		assertThat(request.getValue().key()).isEqualTo("assets/a.png");
	}

	private void publicCopyMissing() {
		when(s3Client
				.headObject(argThat((HeadObjectRequest request) -> request != null
						&& "public-bucket".equals(request.bucket()))))
								.thenThrow(NoSuchKeyException.builder().build());
	}

	@Test
	void publishCopiesToThePublicBucketKeepingTheContentType() {
		publicCopyMissing();
		when(s3Client.headObject(argThat((HeadObjectRequest request) -> request
				.bucket().equals("private-bucket")))).thenReturn(
						HeadObjectResponse.builder().contentType("image/webp").build());

		service.publish("assets/a.webp");

		ArgumentCaptor<CopyObjectRequest> request =
				ArgumentCaptor.forClass(CopyObjectRequest.class);
		verify(s3Client).copyObject(request.capture());
		CopyObjectRequest copy = request.getValue();
		assertThat(copy.sourceBucket()).isEqualTo("private-bucket");
		assertThat(copy.destinationBucket()).isEqualTo("public-bucket");
		assertThat(copy.sourceKey()).isEqualTo("assets/a.webp");
		assertThat(copy.destinationKey()).isEqualTo("assets/a.webp");
		assertThat(copy.metadataDirective()).isEqualTo(MetadataDirective.REPLACE);
		assertThat(copy.contentType()).isEqualTo("image/webp");
		assertThat(copy.cacheControl())
				.isEqualTo(S3StorageService.PUBLIC_CACHE_CONTROL);
	}

	@Test
	void publishDoesNothingWhenThePublicCopyAlreadyExists() {
		service.publish("assets/a.png");

		ArgumentCaptor<HeadObjectRequest> head =
				ArgumentCaptor.forClass(HeadObjectRequest.class);
		verify(s3Client).headObject(head.capture());
		assertThat(head.getValue().bucket()).isEqualTo("public-bucket");
		verify(s3Client, never()).copyObject(any(CopyObjectRequest.class));
	}

	@Test
	void publishFailsWhenNeitherCopyExists() {
		publicCopyMissing();
		when(s3Client.headObject(argThat((HeadObjectRequest request) -> request
				.bucket().equals("private-bucket"))))
						.thenThrow(NoSuchKeyException.builder().build());

		assertThrows(AssetStorageException.class,
				() -> service.publish("assets/a.png"));

		verify(s3Client, never()).copyObject(any(CopyObjectRequest.class));
	}

	@Test
	void presignsGetRequestsForThePrivateBucket() throws Exception {
		PresignedGetObjectRequest presigned =
				org.mockito.Mockito.mock(PresignedGetObjectRequest.class);
		when(presigned.url()).thenReturn(URI
				.create(
						"https://s3.test/private-bucket/assets/a.png?X-Amz-Signature=abc")
				.toURL());
		when(presigner.presignGetObject(any(GetObjectPresignRequest.class)))
				.thenReturn(presigned);

		String url = service.presignedUrl("assets/a.png", Duration.ofMinutes(10));

		assertThat(url).isEqualTo(
				"https://s3.test/private-bucket/assets/a.png?X-Amz-Signature=abc");
		ArgumentCaptor<GetObjectPresignRequest> request =
				ArgumentCaptor.forClass(GetObjectPresignRequest.class);
		verify(presigner).presignGetObject(request.capture());
		assertThat(request.getValue().signatureDuration())
				.isEqualTo(Duration.ofMinutes(10));
		assertThat(request.getValue().getObjectRequest().bucket())
				.isEqualTo("private-bucket");
		assertThat(request.getValue().getObjectRequest().key())
				.isEqualTo("assets/a.png");
	}

	@Test
	void wrapsStoreFailuresOnEveryOperation() {
		when(
				s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
						.thenThrow(SdkClientException.create("unreachable"));
		when(s3Client.deleteObject(any(DeleteObjectRequest.class)))
				.thenThrow(SdkClientException.create("unreachable"));
		when(s3Client.headObject(any(HeadObjectRequest.class)))
				.thenThrow(SdkClientException.create("unreachable"));
		when(presigner.presignGetObject(any(GetObjectPresignRequest.class)))
				.thenThrow(SdkClientException.create("unreachable"));
		var content = new ByteArrayInputStream(new byte[] {1});

		assertThrows(AssetStorageException.class,
				() -> service.put(AssetAccess.PRIVATE, "k", content, 1, "image/png"));
		assertThrows(AssetStorageException.class,
				() -> service.delete(AssetAccess.PRIVATE, "k"));
		assertThrows(AssetStorageException.class, () -> service.publish("k"));
		assertThrows(AssetStorageException.class,
				() -> service.presignedUrl("k", Duration.ofMinutes(1)));
	}

	@Test
	void buildsPublicUrlsWithAndWithoutATrailingSlash() {
		assertThat(service("https://s3.test/public").publicUrl("assets/a.png"))
				.isEqualTo("https://s3.test/public/assets/a.png");
		assertThat(service("https://s3.test/public/").publicUrl("assets/a.png"))
				.isEqualTo("https://s3.test/public/assets/a.png");
	}
}
