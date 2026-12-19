package com.sweetpotato.anywherewithyou.asset.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import com.sweetpotato.anywherewithyou.asset.config.AssetProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetStorageException;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.repository.AssetRepository;
import com.sweetpotato.anywherewithyou.asset.storage.StorageService;

@ExtendWith(MockitoExtension.class)
class AssetCleanupServiceTest {
	private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

	@Mock
	private AssetRepository assetRepository;
	@Mock
	private AssetService assetService;
	@Mock
	private StorageService storageService;

	private AssetCleanupService service;

	@BeforeEach
	void setUp() {
		AssetProperties properties =
				new AssetProperties(16_777_216L, Duration.ofHours(1), 2);
		service = new AssetCleanupService(assetRepository, assetService,
				storageService, properties, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	private void found(AssetStatus status, Instant cutoff, long afterId,
			List<Asset> assets) {
		when(assetRepository
				.findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(eq(status),
						eq(cutoff), eq(afterId), any(Pageable.class))).thenReturn(assets);
	}

	private static Asset asset(long id) {
		return Asset.builder().id(id).storageKey("assets/" + id + ".png").build();
	}

	@Test
	void finishesPendingPublications() {
		Asset first = asset(1);
		Asset second = asset(2);
		found(AssetStatus.PUBLISHING, NOW, 0, List.of(first));
		// second is never fetched: the batch was not full

		assertThat(service.settlePublishing()).isEqualTo(1);

		verify(assetService).completePublish(first);
		verify(assetService, never()).completePublish(second);
	}

	@Test
	void aFailingPublicationDoesNotBlockTheOthers() {
		Asset first = asset(1);
		Asset second = asset(2);
		found(AssetStatus.PUBLISHING, NOW, 0, List.of(first, second));
		found(AssetStatus.PUBLISHING, NOW, 2, List.of());
		doThrow(new AssetStorageException("down", new RuntimeException()))
				.when(assetService).completePublish(first);

		assertThat(service.settlePublishing()).isEqualTo(1);

		verify(assetService).completePublish(second);
	}

	@Test
	void purgesDeletedAssetsFromBothBucketsThenDeletesTheRow() {
		Asset gone = asset(1);
		found(AssetStatus.DELETING, NOW, 0, List.of(gone));

		assertThat(service.purgeDeleted()).isEqualTo(1);

		verify(storageService).delete(AssetAccess.PRIVATE, "assets/1.png");
		verify(storageService).delete(AssetAccess.PUBLIC, "assets/1.png");
		verify(assetRepository).deleteById(1L);
		verify(assetRepository, never()).markDeleted(1L);
	}

	@Test
	void keepsAmarkDeletedWhenSomethingStillReferencesTheRow() {
		Asset referenced = asset(1);
		found(AssetStatus.DELETING, NOW, 0, List.of(referenced));
		doThrow(new DataIntegrityViolationException("fk")).when(assetRepository)
				.deleteById(1L);

		assertThat(service.purgeDeleted()).isEqualTo(1);

		verify(assetRepository).markDeleted(1L);
	}

	@Test
	void leavesTheRowAloneWhenAnObjectCannotBeDeleted() {
		Asset stuck = asset(1);
		Asset fine = asset(2);
		found(AssetStatus.DELETING, NOW, 0, List.of(stuck, fine));
		found(AssetStatus.DELETING, NOW, 2, List.of());
		doThrow(new AssetStorageException("down", new RuntimeException()))
				.when(storageService).delete(AssetAccess.PRIVATE, "assets/1.png");

		assertThat(service.purgeDeleted()).isEqualTo(1);

		verify(assetRepository, never()).deleteById(1L);
		verify(assetRepository).deleteById(2L);
	}

	@Test
	void abandonedUploadsAreThoseOlderThanThePendingTimeout() {
		Instant cutoff = NOW.minus(Duration.ofHours(1));
		Asset abandoned = asset(1);
		found(AssetStatus.PENDING, cutoff, 0, List.of(abandoned));

		assertThat(service.deleteAbandonedUploads()).isEqualTo(1);

		verify(storageService).delete(AssetAccess.PRIVATE, "assets/1.png");
		verify(assetRepository).deleteById(1L);
	}

	@Test
	void walksThroughFullBatchesUsingTheLastIdAsCursor() {
		found(AssetStatus.DELETING, NOW, 0, List.of(asset(1), asset(2)));
		found(AssetStatus.DELETING, NOW, 2, List.of(asset(3)));

		assertThat(service.purgeDeleted()).isEqualTo(3);

		verify(assetRepository).deleteById(3L);
	}

	@Test
	void doesNothingWhenThereIsNothingToSettle() {
		found(AssetStatus.DELETING, NOW, 0, List.of());

		assertThat(service.purgeDeleted()).isZero();

		verify(storageService, never()).delete(any(), any());
	}
}
