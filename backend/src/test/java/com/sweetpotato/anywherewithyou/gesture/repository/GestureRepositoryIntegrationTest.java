package com.sweetpotato.anywherewithyou.gesture.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.repository.AssetRepository;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.testsupport.DatabaseFixtures;
import com.sweetpotato.anywherewithyou.testsupport.RepositoryIntegrationTest;
import com.sweetpotato.anywherewithyou.user.model.User;

@RepositoryIntegrationTest
class GestureRepositoryIntegrationTest extends DatabaseFixtures {
	@Autowired
	private GestureRepository gestureRepository;
	@Autowired
	private AssetRepository assetRepository;

	private UUID alice;
	private UUID bob;
	private long route;
	private int revisions;

	@BeforeEach
	void setUp() {
		alice = newUser("alice@example.com");
		bob = newUser("bob@example.com");
		route = newRoute(alice);
	}

	private long gestureOf(UUID uploader, int createdHoursAgo) {
		return newGesture(newAsset(uploader, "READY", "PRIVATE", 0),
				createdHoursAgo);
	}

	private long attachedGestureOf(UUID uploader, int createdHoursAgo) {
		long gesture = gestureOf(uploader, createdHoursAgo);
		newRevision(route, uploader, gesture, ++revisions);
		return gesture;
	}

	private void flushAndClear() {
		entityManager.flush();
		entityManager.clear();
	}

	@Test
	void countsOnlyTheUsersActiveUnattachedGestures() {
		gestureOf(alice, 0);
		attachedGestureOf(alice, 0);
		newRemovedGesture(newAsset(alice, "DELETING", "PRIVATE", 0), 0);
		gestureOf(bob, 0);

		assertThat(gestureRepository.countUnattachedByUploader(alice)).isEqualTo(1);
		assertThat(gestureRepository.countUnattachedByUploader(bob)).isEqualTo(1);
	}

	@Test
	void findsOnlyOldActiveUnattachedGesturesWithTheirAssetLoaded() {
		long first = gestureOf(alice, 3);
		gestureOf(alice, 0); // too recent
		attachedGestureOf(alice, 3); // in use
		newRemovedGesture(newAsset(alice, "DELETING", "PRIVATE", 0), 3); // removed
		long second = gestureOf(bob, 2);
		Instant cutoff = Instant.now().minus(Duration.ofHours(1));
		flushAndClear();

		List<Gesture> all = gestureRepository.findUnattachedCreatedBefore(cutoff,
				0L, PageRequest.of(0, 10));
		List<Gesture> afterFirst = gestureRepository
				.findUnattachedCreatedBefore(cutoff, first, PageRequest.of(0, 10));
		List<Gesture> pageOfOne = gestureRepository
				.findUnattachedCreatedBefore(cutoff, 0L, PageRequest.of(0, 1));

		assertThat(all).extracting(Gesture::getId).containsExactly(first, second);
		assertThat(afterFirst).extracting(Gesture::getId).containsExactly(second);
		assertThat(pageOfOne).extracting(Gesture::getId).containsExactly(first);
		assertThat(Hibernate.isInitialized(all.get(0).getAsset())).isTrue();
	}

	@Test
	void deleteIfUnattachedOnlyDeletesGesturesNothingUses() {
		long unused = gestureOf(alice, 0);
		long used = attachedGestureOf(alice, 0);
		long removed =
				newRemovedGesture(newAsset(alice, "DELETING", "PRIVATE", 0), 0);

		assertThat(gestureRepository.deleteIfUnattached(unused)).isEqualTo(1);
		assertThat(gestureRepository.deleteIfUnattached(used)).isZero();
		assertThat(gestureRepository.deleteIfUnattached(removed)).isZero();

		entityManager.clear();
		assertThat(gestureRepository.findById(unused)).isEmpty();
		assertThat(gestureRepository.findById(used)).isPresent();
		assertThat(gestureRepository.findById(removed)).isPresent();
	}

	@Test
	void findersIgnoreRemovedGesturesAndOtherUsersUploads() {
		long mine = gestureOf(alice, 0);
		long removed =
				newRemovedGesture(newAsset(alice, "DELETING", "PRIVATE", 0), 0);
		flushAndClear();

		assertThat(gestureRepository.findByIdAndRemovedAtIsNull(mine)).isPresent();
		assertThat(gestureRepository.findByIdAndRemovedAtIsNull(removed)).isEmpty();
		assertThat(gestureRepository
				.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(mine, alice))
						.isPresent();
		assertThat(gestureRepository
				.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(mine, bob)).isEmpty();
		assertThat(gestureRepository
				.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(removed, alice))
						.isEmpty();
	}

	@Test
	void savesAGestureAndMapsItsRemovalColumns() {
		Asset asset = assetRepository.save(
				Asset.builder().uploader(entityManager.getReference(User.class, alice))
						.storageKey("assets/g.png").contentType("image/png").sizeBytes(10L)
						.build());
		Gesture saved = gestureRepository
				.saveAndFlush(Gesture.builder().asset(asset).removedAt(Instant.now())
						.remover(entityManager.getReference(User.class, bob)).build());

		entityManager.clear();
		Gesture loaded = gestureRepository.findById(saved.getId()).orElseThrow();

		assertThat(loaded.isRemoved()).isTrue();
		assertThat(loaded.getRemover().getId()).isEqualTo(bob);
		assertThat(loaded.getCreatedAt()).isNotNull();
		assertThat(loaded.getAsset().getStorageKey()).isEqualTo("assets/g.png");
	}

	@Test
	void aRevisionMapsItsVehicleTypeEnumAndGesture() {
		long gesture = attachedGestureOf(alice, 0);
		long revision = number(
				query("SELECT id FROM route_revisions WHERE gesture_id = ?", gesture));
		flushAndClear();

		RouteRevision loaded = entityManager.find(RouteRevision.class, revision);

		assertThat(loaded.getVehicleType()).isEqualTo(VehicleType.BUS);
		assertThat(loaded.getGesture().getId()).isEqualTo(gesture);
	}
}
