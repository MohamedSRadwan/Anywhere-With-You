package com.sweetpotato.anywherewithyou.asset.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssetCleanupJobTest {
	@Mock
	private AssetCleanupService cleanupService;

	@InjectMocks
	private AssetCleanupJob job;

	@Test
	void settlesPublications() {
		job.settlePublishing();

		verify(cleanupService).settlePublishing();
	}

	@Test
	void purgesDeletedAndAbandonedAssets() {
		job.cleanup();

		verify(cleanupService).purgeDeleted();
		verify(cleanupService).deleteAbandonedUploads();
	}

	@Test
	void neverLetsAFailureEscapeTheScheduler() {
		when(cleanupService.settlePublishing())
				.thenThrow(new IllegalStateException("boom"));
		when(cleanupService.purgeDeleted())
				.thenThrow(new IllegalStateException("boom"));

		assertDoesNotThrow(job::settlePublishing);
		assertDoesNotThrow(job::cleanup);
	}
}
