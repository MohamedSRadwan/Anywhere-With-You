package com.sweetpotato.anywherewithyou.gesture.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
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
import org.springframework.data.domain.Pageable;
import org.springframework.util.unit.DataSize;
import com.sweetpotato.anywherewithyou.gesture.config.GestureProperties;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.gesture.repository.GestureRepository;

@ExtendWith(MockitoExtension.class)
class GestureCleanupServiceTest {
	private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");
	private static final Instant CUTOFF = NOW.minus(Duration.ofHours(24));

	@Mock
	private GestureRepository gestureRepository;
	@Mock
	private GestureService gestureService;

	private GestureCleanupService service;

	@BeforeEach
	void setUp() {
		GestureProperties properties = new GestureProperties(DataSize.ofMegabytes(5),
				10, Duration.ofHours(24), 2);
		service = new GestureCleanupService(gestureRepository, gestureService,
				properties, Clock.fixed(NOW, ZoneOffset.UTC));
	}

	private void found(long afterId, List<Gesture> gestures) {
		when(gestureRepository.findUnattachedCreatedBefore(eq(CUTOFF),
				eq(afterId), any(Pageable.class))).thenReturn(gestures);
	}

	private static Gesture gesture(long id) {
		return Gesture.builder().id(id).build();
	}

	@Test
	void doesNothingWhenEveryUploadIsInUse() {
		found(0, List.of());

		assertThat(service.deleteUnattachedGestures()).isZero();

		verifyNoInteractions(gestureService);
	}

	@Test
	void countsTheGesturesThatWereDeleted() {
		Gesture deleted = gesture(1);
		Gesture attachedMeanwhile = gesture(2);
		found(0, List.of(deleted, attachedMeanwhile));
		found(2, List.of());
		when(gestureService.deleteIfUnattached(deleted)).thenReturn(true);
		when(gestureService.deleteIfUnattached(attachedMeanwhile)).thenReturn(false);

		assertThat(service.deleteUnattachedGestures()).isEqualTo(1);
	}

	@Test
	void aFailureDoesNotBlockTheOtherGestures() {
		Gesture failing = gesture(1);
		Gesture fine = gesture(2);
		found(0, List.of(failing, fine));
		found(2, List.of());
		when(gestureService.deleteIfUnattached(failing))
				.thenThrow(new IllegalStateException("db down"));
		when(gestureService.deleteIfUnattached(fine)).thenReturn(true);

		assertThat(service.deleteUnattachedGestures()).isEqualTo(1);
	}

	@Test
	void walksThroughFullBatchesUsingTheLastIdAsCursor() {
		Gesture a = gesture(1);
		Gesture b = gesture(2);
		Gesture c = gesture(3);
		found(0, List.of(a, b));
		found(2, List.of(c));
		when(gestureService.deleteIfUnattached(any(Gesture.class))).thenReturn(true);

		assertThat(service.deleteUnattachedGestures()).isEqualTo(3);
	}
}
