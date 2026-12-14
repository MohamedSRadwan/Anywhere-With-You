package com.sweetpotato.anywherewithyou.gesture.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class GestureCleanupJob {
	private static final Logger log = LoggerFactory.getLogger(GestureCleanupJob.class);

	private final GestureCleanupService cleanupService;

	@Scheduled(fixedDelayString = "${awy.gestures.cleanup-delay:PT1H}")
	public void cleanup() {
		try {
			int removed = cleanupService.deleteUnattachedGestures();
			if (removed > 0) {
				log.info("Removed {} unattached gestures", removed);
			}
		} catch (RuntimeException exception) {
			log.error("Gesture cleanup failed", exception);
		}
	}
}
