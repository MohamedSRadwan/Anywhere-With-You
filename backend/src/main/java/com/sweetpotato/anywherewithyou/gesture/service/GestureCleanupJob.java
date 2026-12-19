package com.sweetpotato.anywherewithyou.gesture.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class GestureCleanupJob {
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
