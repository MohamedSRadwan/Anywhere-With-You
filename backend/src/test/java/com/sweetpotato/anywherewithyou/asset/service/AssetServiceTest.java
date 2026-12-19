package com.sweetpotato.anywherewithyou.asset.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.io.InputStream;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import com.sweetpotato.anywherewithyou.asset.config.StorageProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetStorageException;
import com.sweetpotato.anywherewithyou.asset.exception.AssetTooLargeException;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;
import com.sweetpotato.anywherewithyou.asset.exception.UnsupportedAssetTypeException;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.processing.AssetProcessor;
import com.sweetpotato.anywherewithyou.asset.repository.AssetRepository;
import com.sweetpotato.anywherewithyou.asset.storage.StorageService;
import com.sweetpotato.anywherewithyou.user.model.User;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {
	private static final Duration TTL = Duration.ofMinutes(30);
	private static final byte[] PNG_HEADER =
			{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
	private static final byte[] GIF_HEADER = {'G', 'I', 'F', '8', '9', 'a'};
	private static final AssetPolicy PNG_ONLY =
			new AssetPolicy(Set.of("image/png"), 1024);

	@Mock
	private AssetRepository assetRepository;
	@Mock
	private StorageService storageService;
	@Mock
	private AssetProcessor processor;

	private final User uploader = User.builder().build();
	private AssetService service;

	@BeforeEach
	void setUp() {
		service = new AssetService(assetRepository, storageService,
				List.of(processor), new StorageProperties("private", "public",
						"https://cdn.test/public", TTL));
	}

	private static MockMultipartFile file(byte[] header, int size,
			String claimedType) {
		return new MockMultipartFile("file", "x", claimedType,
				Arrays.copyOf(header, size));
	}

	private void saveAssignsId(long id) {
		when(assetRepository.save(any(Asset.class))).thenAnswer(invocation -> {
			Asset asset = invocation.getArgument(0);
			asset.setId(id);
			return asset;
		});
	}

	@Test
	void storesTheProcessedBytesPrivatelyAfterRecordingTheRow() {
		byte[] processed = {9, 9, 9, 9, 9};
		when(processor.supports("image/png")).thenReturn(true);
		when(processor.process(eq("image/png"), any(byte[].class)))
				.thenReturn(processed);
		saveAssignsId(7L);

		// The claimed type is ignored; the content decides.
		Asset asset = service.storePrivate(uploader, PNG_ONLY,
				file(PNG_HEADER, 64, "image/jpeg"));

		ArgumentCaptor<Asset> saved = ArgumentCaptor.forClass(Asset.class);
		ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
		InOrder order = inOrder(assetRepository, storageService);
		order.verify(assetRepository).save(saved.capture());
		order.verify(storageService).put(eq(AssetAccess.PRIVATE), key.capture(),
				any(InputStream.class), eq((long) processed.length), eq("image/png"));
		assertThat(key.getValue()).matches("assets/[0-9a-f-]{36}\\.png");
		assertThat(saved.getValue().getStorageKey()).isEqualTo(key.getValue());
		assertThat(asset.getId()).isEqualTo(7L);
		assertThat(asset.getUploader()).isSameAs(uploader);
		assertThat(asset.getContentType()).isEqualTo("image/png");
		assertThat(asset.getSizeBytes()).isEqualTo(processed.length);
		assertThat(asset.getStatus()).isEqualTo(AssetStatus.PENDING);
		assertThat(asset.getAccess()).isEqualTo(AssetAccess.PRIVATE);
	}

	@Test
	void storesTheOriginalBytesWhenNoProcessorHandlesTheType() {
		when(processor.supports("image/png")).thenReturn(false);
		saveAssignsId(1L);

		Asset asset = service.storePrivate(uploader, PNG_ONLY,
				file(PNG_HEADER, 64, "image/png"));

		assertThat(asset.getSizeBytes()).isEqualTo(64L);
		verify(storageService).put(eq(AssetAccess.PRIVATE), anyString(),
				any(InputStream.class), eq(64L), eq("image/png"));
	}

	@Test
	void rejectsEmptyFiles() {
		var empty = new MockMultipartFile("file", "x", "image/png", new byte[0]);

		assertThrows(InvalidAssetException.class,
				() -> service.storePrivate(uploader, PNG_ONLY, empty));

		verifyNoInteractions(assetRepository, storageService);
	}

	@Test
	void rejectsFilesOverThePolicyLimit() {
		var big = file(PNG_HEADER, 1025, "image/png");

		assertThrows(AssetTooLargeException.class,
				() -> service.storePrivate(uploader, PNG_ONLY, big));

		verifyNoInteractions(assetRepository, storageService);
	}

	@Test
	void rejectsTypesTheFeatureDoesNotAllow() {
		var gif = file(GIF_HEADER, 64, "image/png");

		assertThrows(UnsupportedAssetTypeException.class,
				() -> service.storePrivate(uploader, PNG_ONLY, gif));

		verifyNoInteractions(assetRepository, storageService);
	}

	@Test
	void rejectsContentThatIsNotAnImageEvenIfClaimedToBe() {
		var markup = new MockMultipartFile("file", "x.png", "image/png",
				"<svg onload=alert(1)></svg>".getBytes());

		assertThrows(UnsupportedAssetTypeException.class,
				() -> service.storePrivate(uploader, PNG_ONLY, markup));

		verifyNoInteractions(assetRepository, storageService);
	}

	@Test
	void savesNothingWhenProcessingRejectsTheFile() {
		when(processor.supports("image/png")).thenReturn(true);
		when(processor.process(eq("image/png"), any(byte[].class)))
				.thenThrow(new InvalidAssetException("corrupt"));

		assertThrows(InvalidAssetException.class, () -> service
				.storePrivate(uploader, PNG_ONLY, file(PNG_HEADER, 64, "image/png")));

		verifyNoInteractions(assetRepository, storageService);
	}

	@Test
	void discardsTheRowAndObjectWhenTheUploadFails() {
		when(processor.supports("image/png")).thenReturn(false);
		saveAssignsId(5L);
		doThrow(new AssetStorageException("down", new RuntimeException()))
				.when(storageService)
				.put(any(), anyString(), any(), anyLong(), anyString());

		assertThrows(AssetStorageException.class, () -> service
				.storePrivate(uploader, PNG_ONLY, file(PNG_HEADER, 64, "image/png")));

		ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
		verify(storageService).delete(eq(AssetAccess.PRIVATE), key.capture());
		assertThat(key.getValue()).startsWith("assets/");
		verify(assetRepository).deleteById(5L);
	}

	@Test
	void markReadyFailsIfTheUploadWasAlreadyCleanedUp() {
		when(assetRepository.markReady(3L)).thenReturn(1, 0);

		service.markReady(3L);

		assertThrows(InvalidAssetException.class, () -> service.markReady(3L));
	}

	@Test
	void discardNeverThrowsAndLeavesTheRowForCleanupOnFailure() {
		Asset asset = Asset.builder().id(4L).storageKey("assets/a.png").build();
		doThrow(new AssetStorageException("down", new RuntimeException()))
				.when(storageService).delete(AssetAccess.PRIVATE, "assets/a.png");

		service.discard(asset);

		verify(assetRepository, never()).deleteById(anyLong());
	}

	@Test
	void publishAndDeleteRequestsAreRecordedInTheDatabaseOnly() {
		service.requestPublish(8L);
		service.markDeleting(9L);

		verify(assetRepository).markPublishing(8L);
		verify(assetRepository).markDeleting(9L);
		verifyNoInteractions(storageService);
	}

	@Test
	void completesPublishingByPublishingDeletingThePrivateObjectAndFlippingTheRow() {
		Asset asset = publishing();

		service.completePublish(asset);

		InOrder order = inOrder(storageService, assetRepository);
		order.verify(storageService).publish("assets/a.png");
		order.verify(storageService).delete(AssetAccess.PRIVATE, "assets/a.png");
		order.verify(assetRepository).markPublic(6L);
	}

	@Test
	void aFailedPublishLeavesThePrivateObjectAndTheRowUntouched() {
		Asset asset = publishing();
		doThrow(new AssetStorageException("down", new RuntimeException()))
				.when(storageService).publish("assets/a.png");

		assertThrows(AssetStorageException.class,
				() -> service.completePublish(asset));

		verify(storageService, never()).delete(any(), anyString());
		verify(assetRepository, never()).markPublic(anyLong());
	}

	@Test
	void completePublishIgnoresAssetsThatAreNotPublishing() {
		Asset asset = publishing();
		asset.setStatus(AssetStatus.READY);

		service.completePublish(asset);

		verifyNoInteractions(storageService, assetRepository);
	}

	@Test
	void publicAssetsGetAStableUrlForEveryone() {
		when(storageService.publicUrl("assets/a.png"))
				.thenReturn("https://cdn.test/public/assets/a.png");

		Asset asset = asset(AssetStatus.READY, AssetAccess.PUBLIC);

		assertThat(service.urlFor(asset, false))
				.contains("https://cdn.test/public/assets/a.png");
		assertThat(service.urlFor(asset, true))
				.contains("https://cdn.test/public/assets/a.png");
	}

	@Test
	void privateAssetsGetASignedUrlOnlyForAuthorisedViewers() {
		when(storageService.presignedUrl("assets/a.png", TTL))
				.thenReturn("https://signed");

		Asset ready = asset(AssetStatus.READY, AssetAccess.PRIVATE);
		Asset publishing = asset(AssetStatus.PUBLISHING, AssetAccess.PRIVATE);

		assertThat(service.urlFor(ready, true)).contains("https://signed");
		assertThat(service.urlFor(publishing, true)).contains("https://signed");
		assertThat(service.urlFor(ready, false)).isEmpty();
		assertThat(service.urlFor(publishing, false)).isEmpty();
	}

	@Test
	void assetsThatAreNotLiveHaveNoUrl() {
		for (AssetStatus status : List.of(AssetStatus.PENDING, AssetStatus.DELETING,
				AssetStatus.DELETED)) {
			assertThat(service.urlFor(asset(status, AssetAccess.PUBLIC), true))
					.isEmpty();
		}
	}

	private static Asset asset(AssetStatus status, AssetAccess access) {
		return Asset.builder().id(6L).storageKey("assets/a.png")
				.contentType("image/png").status(status).access(access).build();
	}

	private static Asset publishing() {
		return asset(AssetStatus.PUBLISHING, AssetAccess.PRIVATE);
	}
}
