package com.sweetpotato.anywherewithyou.gesture.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.unit.DataSize;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.service.AssetPolicy;
import com.sweetpotato.anywherewithyou.asset.service.AssetService;
import com.sweetpotato.anywherewithyou.gesture.config.GestureProperties;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.exception.GestureInUseException;
import com.sweetpotato.anywherewithyou.gesture.exception.UploadQuotaExceededException;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.gesture.repository.GestureRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class GestureServiceTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
	private static final UUID MODERATOR_ID =
			UUID.fromString("0a1b2c3d-1111-2222-3333-444455556666");
	private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

	@Mock
	private GestureRepository gestureRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private AssetService assetService;
	@Mock
	private TransactionTemplate transactionTemplate;

	private GestureService service;
	private final User user = User.builder().id(USER_ID).build();
	private final MockMultipartFile file =
			new MockMultipartFile("file", "x.png", "image/png", new byte[] {1, 2, 3});

	@BeforeEach
	void setUp() {
		GestureProperties properties = new GestureProperties(
				DataSize.ofMegabytes(5), 3, Duration.ofHours(24), 100);
		service =
				new GestureService(gestureRepository, userRepository, assetService,
						properties, transactionTemplate, Clock.fixed(NOW, ZoneOffset.UTC));
		lenient().when(transactionTemplate.execute(any())).thenAnswer(
				invocation -> ((TransactionCallback<?>) invocation.getArgument(0))
						.doInTransaction(null));
	}

	private static Asset asset(long id, AssetStatus status) {
		return Asset.builder().id(id).storageKey("assets/a.png")
				.contentType("image/png").sizeBytes(2048L).status(status)
				.access(AssetAccess.PRIVATE).build();
	}

	private static Gesture gesture(long id, Asset asset) {
		return Gesture.builder().id(id).asset(asset).build();
	}

	@Test
	void uploadStoresAPrivateGestureAndReturnsAPreviewUrl() {
		Asset pending = asset(7, AssetStatus.PENDING);
		when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
		when(gestureRepository.countUnattachedByUploader(USER_ID)).thenReturn(2L);
		when(assetService.storePrivate(eq(user), any(AssetPolicy.class), eq(file)))
				.thenReturn(pending);
		when(gestureRepository.save(any(Gesture.class))).thenAnswer(invocation -> {
			Gesture saved = invocation.getArgument(0);
			saved.setId(11L);
			return saved;
		});
		when(assetService.urlFor(pending, true))
				.thenReturn(Optional.of("https://signed"));

		GestureDTO result = service.upload(USER_ID, file);

		verify(assetService).markReady(7L);
		assertThat(result)
				.isEqualTo(new GestureDTO(11L, "https://signed", "image/png", 2048));
		assertThat(pending.getStatus()).isEqualTo(AssetStatus.READY);
	}

	@Test
	void uploadPassesTheGesturePolicyToThePipeline() {
		Asset pending = asset(7, AssetStatus.PENDING);
		when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
		when(gestureRepository.countUnattachedByUploader(USER_ID)).thenReturn(0L);
		when(assetService.storePrivate(eq(user), any(AssetPolicy.class), eq(file)))
				.thenAnswer(invocation -> {
					AssetPolicy policy = invocation.getArgument(1);
					assertThat(policy.maximumSize()).isEqualTo(5L * 1024 * 1024);
					assertThat(policy.allowedContentTypes()).containsExactlyInAnyOrder(
							"image/png", "image/jpeg", "image/gif", "image/webp");
					return pending;
				});
		when(gestureRepository.save(any(Gesture.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
		when(assetService.urlFor(any(Asset.class), eq(true)))
				.thenReturn(Optional.empty());

		service.upload(USER_ID, file);

		verify(assetService).markReady(7L);
	}

	@Test
	void uploadIsRefusedOnceTheUserHasTooManyUnusedUploads() {
		when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
		when(gestureRepository.countUnattachedByUploader(USER_ID)).thenReturn(3L);

		assertThrows(UploadQuotaExceededException.class,
				() -> service.upload(USER_ID, file));

		verifyNoInteractions(assetService);
	}

	@Test
	void uploadFailsForAnUnknownUser() {
		when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> service.upload(USER_ID, file));

		verifyNoInteractions(assetService, gestureRepository);
	}

	@Test
	void uploadDiscardsTheAssetWhenTheGestureCannotBeSaved() {
		Asset pending = asset(7, AssetStatus.PENDING);
		when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
		when(gestureRepository.countUnattachedByUploader(USER_ID)).thenReturn(0L);
		when(assetService.storePrivate(eq(user), any(AssetPolicy.class), eq(file)))
				.thenReturn(pending);
		when(gestureRepository.save(any(Gesture.class)))
				.thenThrow(new IllegalStateException("db down"));

		assertThrows(IllegalStateException.class,
				() -> service.upload(USER_ID, file));

		verify(assetService).discard(pending);
	}

	@Test
	void uploadDiscardsTheAssetWhenItExpiredBeforeBeingMarkedReady() {
		Asset pending = asset(7, AssetStatus.PENDING);
		when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
		when(gestureRepository.countUnattachedByUploader(USER_ID)).thenReturn(0L);
		when(assetService.storePrivate(eq(user), any(AssetPolicy.class), eq(file)))
				.thenReturn(pending);
		doThrow(new InvalidAssetException("expired")).when(assetService)
				.markReady(7L);

		assertThrows(InvalidAssetException.class,
				() -> service.upload(USER_ID, file));

		verify(assetService).discard(pending);
		verify(gestureRepository, never()).save(any());
	}

	@Test
	void requireOwnedGestureFindsActiveGesturesOfTheUploader() {
		Gesture gesture = gesture(1, asset(1, AssetStatus.READY));
		when(gestureRepository.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(1L,
				USER_ID)).thenReturn(Optional.of(gesture));

		assertThat(service.requireOwnedGesture(1L, USER_ID)).isSameAs(gesture);
	}

	@Test
	void requireOwnedGestureHidesOthersAndRemovedGestures() {
		when(gestureRepository.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(1L,
				USER_ID)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> service.requireOwnedGesture(1L, USER_ID));
	}

	@Test
	void requireActiveGestureRejectsMissingOrRemovedGestures() {
		Gesture gesture = gesture(1, asset(1, AssetStatus.READY));
		when(gestureRepository.findByIdAndRemovedAtIsNull(1L))
				.thenReturn(Optional.of(gesture));
		when(gestureRepository.findByIdAndRemovedAtIsNull(2L))
				.thenReturn(Optional.empty());

		assertThat(service.requireActiveGesture(1L)).isSameAs(gesture);
		assertThrows(ResourceNotFoundException.class,
				() -> service.requireActiveGesture(2L));
	}

	@Test
	void requestPublishAsksForTheAssetToBePublished() {
		when(gestureRepository.findByIdAndRemovedAtIsNull(1L))
				.thenReturn(Optional.of(gesture(1, asset(9, AssetStatus.READY))));

		service.requestPublish(1L);

		verify(assetService).requestPublish(9L);
	}

	@Test
	void requestPublishLeavesRemovedOrMissingGesturesAlone() {
		when(gestureRepository.findByIdAndRemovedAtIsNull(1L))
				.thenReturn(Optional.empty());

		service.requestPublish(1L);

		verifyNoInteractions(assetService);
	}

	@Test
	void removeTakesTheGestureDownAndSchedulesItsAssetForDeletion() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.READY));
		User moderator = User.builder().id(MODERATOR_ID).build();
		when(gestureRepository.findById(1L)).thenReturn(Optional.of(gesture));
		when(userRepository.findById(MODERATOR_ID))
				.thenReturn(Optional.of(moderator));

		service.remove(1L, MODERATOR_ID);

		assertThat(gesture.isRemoved()).isTrue();
		assertThat(gesture.getRemovedAt()).isEqualTo(NOW);
		assertThat(gesture.getRemover()).isSameAs(moderator);
		verify(assetService).markDeleting(9L);
	}

	@Test
	void removingAnAlreadyRemovedGestureDoesNothing() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.DELETING));
		gesture.setRemovedAt(NOW);
		when(gestureRepository.findById(1L)).thenReturn(Optional.of(gesture));

		service.remove(1L, MODERATOR_ID);

		verifyNoInteractions(assetService, userRepository);
	}

	@Test
	void removeFailsForUnknownGesturesAndModerators() {
		when(gestureRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class,
				() -> service.remove(1L, MODERATOR_ID));

		when(gestureRepository.findById(2L))
				.thenReturn(Optional.of(gesture(2, asset(9, AssetStatus.READY))));
		when(userRepository.findById(MODERATOR_ID)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class,
				() -> service.remove(2L, MODERATOR_ID));
		verifyNoInteractions(assetService);
	}

	@Test
	void toDtoShowsTheUrlTheAssetServiceAllows() {
		Asset asset = asset(9, AssetStatus.READY);
		when(assetService.urlFor(asset, false)).thenReturn(Optional.empty());
		when(assetService.urlFor(asset, true))
				.thenReturn(Optional.of("https://signed"));
		Gesture gesture = gesture(1, asset);

		assertThat(service.toDto(gesture, false).url()).isNull();
		assertThat(service.toDto(gesture, true))
				.isEqualTo(new GestureDTO(1L, "https://signed", "image/png", 2048));
	}

	@Test
	void deleteIfUnattachedDeletesTheGestureAndSchedulesItsAssetForDeletion() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.READY));
		when(gestureRepository.deleteIfUnattached(1L)).thenReturn(1);

		assertThat(service.deleteIfUnattached(gesture)).isTrue();

		verify(assetService).markDeleting(9L);
	}

	@Test
	void deleteIfUnattachedLeavesGesturesThatRevisionsUse() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.READY));
		when(gestureRepository.deleteIfUnattached(1L)).thenReturn(0);

		assertThat(service.deleteIfUnattached(gesture)).isFalse();

		verifyNoInteractions(assetService);
	}

	@Test
	void usersCanDeleteTheirOwnUnusedUploads() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.READY));
		when(gestureRepository.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(1L,
				USER_ID)).thenReturn(Optional.of(gesture));
		when(gestureRepository.deleteIfUnattached(1L)).thenReturn(1);

		service.deleteOwnUnattached(1L, USER_ID);

		verify(assetService).markDeleting(9L);
	}

	@Test
	void usersCannotDeleteOthersUploadsOrRemovedGestures() {
		when(gestureRepository.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(1L,
				USER_ID)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
				() -> service.deleteOwnUnattached(1L, USER_ID));

		verify(gestureRepository, never()).deleteIfUnattached(any());
		verifyNoInteractions(assetService);
	}

	@Test
	void usersCannotDeleteAGestureThatARevisionUses() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.READY));
		when(gestureRepository.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(1L,
				USER_ID)).thenReturn(Optional.of(gesture));
		when(gestureRepository.deleteIfUnattached(1L)).thenReturn(0);

		assertThrows(GestureInUseException.class,
				() -> service.deleteOwnUnattached(1L, USER_ID));

		verifyNoInteractions(assetService);
	}

	@Test
	void toDtoNeverShowsARemovedGesture() {
		Gesture gesture = gesture(1, asset(9, AssetStatus.DELETED));
		gesture.setRemovedAt(NOW);

		assertThat(service.toDto(gesture, true).url()).isNull();

		verifyNoInteractions(assetService);
	}
}
