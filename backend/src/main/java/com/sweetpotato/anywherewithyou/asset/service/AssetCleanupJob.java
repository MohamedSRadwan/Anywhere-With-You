package com.sweetpotato.anywherewithyou.asset.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class AssetCleanupJob {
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
