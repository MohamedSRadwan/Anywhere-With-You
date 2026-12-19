package com.sweetpotato.anywherewithyou.gesture.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GestureCleanupJobTest {
	@Mock
	private GestureCleanupService cleanupService;

	@InjectMocks
	private GestureCleanupJob job;

	@Test
	void runsTheCleanup() {
		when(cleanupService.deleteUnattachedGestures()).thenReturn(2);

		job.cleanup();

		verify(cleanupService).deleteUnattachedGestures();
	}

	@Test
	void neverLetsAFailureEscapeTheScheduler() {
		when(cleanupService.deleteUnattachedGestures())
				.thenThrow(new IllegalStateException("boom"));

		assertDoesNotThrow(job::cleanup);
	}
}
