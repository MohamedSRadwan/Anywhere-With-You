package com.sweetpotato.anywherewithyou.gesture.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.gesture.config.GestureProperties;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.gesture.repository.GestureRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class GestureCleanupService {
	private static final Logger log =
			LoggerFactory.getLogger(GestureCleanupService.class);
	private static final int MAXIMUM_ROUNDS = 50;

	private final GestureRepository gestureRepository;
	private final GestureService gestureService;
	private final GestureProperties properties;
	private final Clock clock;

	public int deleteUnattachedGestures() {
		Instant cutoff =
				Instant.now(clock).minus(properties.unattachedGracePeriod());
		int batchSize = properties.cleanupBatchSize();

		long lastId = 0;
		int removed = 0;
		for (int round = 0; round < MAXIMUM_ROUNDS; round++) {
			List<Gesture> batch = gestureRepository.findUnattachedCreatedBefore(
					cutoff, lastId, PageRequest.of(0, batchSize));

			for (Gesture gesture : batch) {
				try {
					if (gestureService.deleteIfUnattached(gesture)) {
						removed++;
					}
				} catch (RuntimeException exception) {
					log.warn("Could not remove unattached gesture {}; will retry",
							gesture.getId(), exception);
				}
			}

			if (batch.size() < batchSize) {
				break;
			}

			lastId = batch.get(batch.size() - 1).getId();
		}

		return removed;
	}
}
