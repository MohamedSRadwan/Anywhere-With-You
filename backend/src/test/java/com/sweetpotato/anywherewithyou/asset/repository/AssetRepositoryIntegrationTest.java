package com.sweetpotato.anywherewithyou.asset.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.testsupport.DatabaseFixtures;
import com.sweetpotato.anywherewithyou.testsupport.RepositoryIntegrationTest;
import com.sweetpotato.anywherewithyou.user.model.User;

@RepositoryIntegrationTest
class AssetRepositoryIntegrationTest extends DatabaseFixtures {
	@Autowired
	private AssetRepository assetRepository;

	private UUID user;

	@BeforeEach
	void setUp() {
		user = newUser("uploader@example.com");
	}

	private Asset reload(long id) {
		entityManager.flush();
		entityManager.clear();
		return assetRepository.findById(id).orElseThrow();
	}

	@Test
	void mapsANewAssetWithItsDatabaseGeneratedTimestamps() {
		Asset saved = assetRepository.saveAndFlush(
				Asset.builder().uploader(entityManager.getReference(User.class, user))
						.storageKey("assets/new.png").contentType("image/png")
						.sizeBytes(5_000_000_000L).build());

		Asset loaded = reload(saved.getId());

		assertThat(loaded.getStatus()).isEqualTo(AssetStatus.PENDING);
		assertThat(loaded.getAccess()).isEqualTo(AssetAccess.PRIVATE);
		assertThat(loaded.getSizeBytes()).isEqualTo(5_000_000_000L);
		assertThat(loaded.getCreatedAt()).isNotNull();
		assertThat(loaded.getUpdatedAt()).isNotNull();
	}

	@Test
	void markReadyOnlyAffectsPendingAssets() {
		long pending = newAsset(user, "PENDING", "PRIVATE", 0);
		long ready = newAsset(user, "READY", "PRIVATE", 0);
		long deleting = newAsset(user, "DELETING", "PRIVATE", 0);

		assertThat(assetRepository.markReady(pending)).isEqualTo(1);
		assertThat(assetRepository.markReady(pending)).isZero();
		assertThat(assetRepository.markReady(ready)).isZero();
		assertThat(assetRepository.markReady(deleting)).isZero();

		assertThat(reload(pending).getStatus()).isEqualTo(AssetStatus.READY);
		assertThat(reload(deleting).getStatus()).isEqualTo(AssetStatus.DELETING);
	}

	@Test
	void requestPublishOnlyAffectsReadyPrivateAssets() {
		long privateReady = newAsset(user, "READY", "PRIVATE", 0);
		long publicReady = newAsset(user, "READY", "PUBLIC", 0);
		long pending = newAsset(user, "PENDING", "PRIVATE", 0);
		long deleting = newAsset(user, "DELETING", "PRIVATE", 0);

		assertThat(assetRepository.markPublishing(privateReady)).isEqualTo(1);
		assertThat(assetRepository.markPublishing(privateReady)).isZero();
		assertThat(assetRepository.markPublishing(publicReady)).isZero();
		assertThat(assetRepository.markPublishing(pending)).isZero();
		assertThat(assetRepository.markPublishing(deleting)).isZero();

		assertThat(reload(privateReady).getStatus())
				.isEqualTo(AssetStatus.PUBLISHING);
		assertThat(reload(publicReady).getStatus()).isEqualTo(AssetStatus.READY);
	}

	@Test
	void markPublicFlipsPublishingAssetsToReadyAndPublic() {
		long publishing = newAsset(user, "PUBLISHING", "PRIVATE", 0);
		long ready = newAsset(user, "READY", "PRIVATE", 0);

		assertThat(assetRepository.markPublic(publishing)).isEqualTo(1);
		assertThat(assetRepository.markPublic(ready)).isZero();

		Asset flipped = reload(publishing);
		assertThat(flipped.getStatus()).isEqualTo(AssetStatus.READY);
		assertThat(flipped.getAccess()).isEqualTo(AssetAccess.PUBLIC);
		assertThat(reload(ready).getAccess()).isEqualTo(AssetAccess.PRIVATE);
	}

	@Test
	void markDeletingAcceptsReadyAndPublishingAssetsOnly() {
		long ready = newAsset(user, "READY", "PRIVATE", 0);
		long publishing = newAsset(user, "PUBLISHING", "PRIVATE", 0);
		long pending = newAsset(user, "PENDING", "PRIVATE", 0);
		long deleted = newAsset(user, "DELETED", "PRIVATE", 0);

		assertThat(assetRepository.markDeleting(ready)).isEqualTo(1);
		assertThat(assetRepository.markDeleting(publishing)).isEqualTo(1);
		assertThat(assetRepository.markDeleting(pending)).isZero();
		assertThat(assetRepository.markDeleting(deleted)).isZero();

		assertThat(reload(ready).getStatus()).isEqualTo(AssetStatus.DELETING);
		assertThat(reload(publishing).getStatus()).isEqualTo(AssetStatus.DELETING);
		assertThat(reload(pending).getStatus()).isEqualTo(AssetStatus.PENDING);
	}

	@Test
	void markDeletedSetsTheAssetStatusToDeleted() {
		long deleting = newAsset(user, "DELETING", "PRIVATE", 0);

		assertThat(assetRepository.markDeleted(deleting)).isEqualTo(1);

		assertThat(reload(deleting).getStatus()).isEqualTo(AssetStatus.DELETED);
	}

	@Test
	void deleteRemovesAnUnreferencedAsset() {
		long asset = newAsset(user, "DELETING", "PRIVATE", 0);

		assetRepository.deleteById(asset);
		assetRepository.flush();

		entityManager.clear();
		assertThat(assetRepository.findById(asset)).isEmpty();
	}

	@Test
	void deleteFailsWhileAGestureStillReferencesTheAsset() {
		long asset = newAsset(user, "DELETING", "PRIVATE", 0);
		newGesture(asset, 0);

		assertThrows(DataIntegrityViolationException.class, () -> {
			assetRepository.deleteById(asset);
			assetRepository.flush();
		});
	}

	@Test
	void findsAssetsInAStatusThatHaveNotChangedSinceTheCutoff() {
		long oldest = newAsset(user, "DELETING", "PRIVATE", 5);
		long older = newAsset(user, "DELETING", "PRIVATE", 4);
		newAsset(user, "DELETING", "PRIVATE", 0); // changed too recently
		newAsset(user, "READY", "PRIVATE", 6); // other status
		Instant cutoff = Instant.now().minus(Duration.ofHours(1));
		entityManager.flush();
		entityManager.clear();

		List<Asset> all = assetRepository
				.findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(
						AssetStatus.DELETING, cutoff, 0L, PageRequest.of(0, 10));
		List<Asset> afterOldest = assetRepository
				.findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(
						AssetStatus.DELETING, cutoff, oldest, PageRequest.of(0, 10));
		List<Asset> firstPageOfOne = assetRepository
				.findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(
						AssetStatus.DELETING, cutoff, 0L, PageRequest.of(0, 1));

		assertThat(all).extracting(Asset::getId).containsExactly(oldest, older);
		assertThat(afterOldest).extracting(Asset::getId).containsExactly(older);
		assertThat(firstPageOfOne).extracting(Asset::getId).containsExactly(oldest);
	}
}
