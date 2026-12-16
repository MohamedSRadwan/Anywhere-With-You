package com.sweetpotato.anywherewithyou.asset.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.asset.config.AssetProperties;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.repository.AssetRepository;
import com.sweetpotato.anywherewithyou.asset.storage.StorageService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AssetCleanupService {
	private static final Logger log =
			LoggerFactory.getLogger(AssetCleanupService.class);

	private static final int MAXIMUM_ROUNDS = 50;

	private final AssetRepository assetRepository;
	private final AssetService assetService;
	private final StorageService storageService;
	private final AssetProperties properties;
	private final Clock clock;

	public int settlePublishing() {
		return drain(AssetStatus.PUBLISHING, Instant.now(clock),
				assetService::completePublish);
	}

	public int deleteAbandonedUploads() {
		Instant cutoff = Instant.now(clock).minus(properties.pendingTimeout());

		return drain(AssetStatus.PENDING, cutoff, this::delete);
	}

	public int purgeDeleted() {
		return drain(AssetStatus.DELETING, Instant.now(clock), this::delete);
	}

	private void delete(Asset asset) {
		storageService.delete(AssetAccess.PRIVATE, asset.getStorageKey());
		storageService.delete(AssetAccess.PUBLIC, asset.getStorageKey());
		try {
			assetRepository.deleteById(asset.getId());
			assetRepository.flush();
		} catch (DataIntegrityViolationException stillReferenced) {
			assetRepository.markDeleted(asset.getId());
		}
	}

	private int drain(AssetStatus status, Instant cutoff,
			Consumer<Asset> action) {
		int batchSize = properties.cleanupBatchSize();

		long lastId = 0;
		int handled = 0;
		for (int round = 0; round < MAXIMUM_ROUNDS; round++) {
			List<Asset> batch = assetRepository
					.findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(status,
							cutoff, lastId, PageRequest.of(0, batchSize));

			for (Asset asset : batch) {
				try {
					action.accept(asset);
					handled++;
				} catch (RuntimeException exception) {
					log.warn("Could not settle asset {} ({}), will retry", asset.getId(),
							status, exception);
				}
			}

			if (batch.size() < batchSize) {
				break;
			}

			lastId = batch.get(batch.size() - 1).getId();
		}

		return handled;
	}
}
