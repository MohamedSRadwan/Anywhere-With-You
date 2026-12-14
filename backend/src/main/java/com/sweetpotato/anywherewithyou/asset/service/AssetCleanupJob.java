package com.sweetpotato.anywherewithyou.asset.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class AssetCleanupJob {
	private static final Logger log =
			LoggerFactory.getLogger(AssetCleanupJob.class);

	private final AssetCleanupService cleanupService;

	@Scheduled(fixedDelayString = "${awy.assets.publish-sweep-delay:PT30S}")
	public void settlePublishing() {
		try {
			int handled = cleanupService.settlePublishing();
			if (handled > 0) {
				log.info("Published {} assets", handled);
			}
		} catch (RuntimeException exception) {
			log.error("Settling published assets failed", exception);
		}
	}

	@Scheduled(fixedDelayString = "${awy.assets.cleanup-delay:PT5M}")
	public void cleanup() {
		try {
			int deleted = cleanupService.purgeDeleted();
			int abandoned = cleanupService.deleteAbandonedUploads();
			if (deleted + abandoned > 0) {
				log.info("Purged {} deleted and {} abandoned assets", deleted,
						abandoned);
			}
		} catch (RuntimeException exception) {
			log.error("Asset cleanup failed", exception);
		}
	}
}
