package com.sweetpotato.anywherewithyou.routing.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.Network;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SegmentUse;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.State;

class SeedRoutesTest {

	private final Network network = SeedRoutes.network();

	@Test
	void theSeedIsConsistent() {
		// all() validates: unique keys and ids, known references, no gap between segments.
		List<SeedRoute> routes = SeedRoutes.all();

		long real = routes.stream().filter(r -> !r.titleEn().startsWith(SeedRoutes.TEST_PREFIX)).count();
		long fixtures = routes.stream().filter(r -> r.titleEn().startsWith(SeedRoutes.TEST_PREFIX)).count();
		assertThat(real).isEqualTo(14); // seven lines, both ways
		assertThat(fixtures).isEqualTo(11);
	}

	@Test
	void everySeedDescriptionCarriesTheMarkerSoTheSeederCanFindItsRows() {
		for (SeedRoute route : SeedRoutes.all()) {
			assertThat(route.descriptionEn()).contains(SeedRoutes.SEED_MARKER);
		}
	}

	@Test
	void reversingFlipsTheOrderAndEachDirection() {
		List<SegmentUse> forward = List.of(new SegmentUse("a", false), new SegmentUse("b", true));

		List<SegmentUse> back = SeedRoutes.reverse(forward);

		assertThat(back).isEqualTo(List.of(new SegmentUse("b", false), new SegmentUse("a", true)));
	}

	@Test
	void aRoutePathIsItsSegmentsJoinedWithoutRepeatingJunctions() {
		SeedRoute route = SeedRoutes.byTitle().get("[TEST] T1 Southbound microbus");

		List<double[]> path = SeedRoutes.routePath(route, key -> network.straightGeometry(network.segment(key)));

		assertThat(path.size()).isEqualTo(3); // A0, MID, A1: MID once, not twice
		assertThat(path.getFirst()[0]).isEqualTo(network.node("t_a0").lat());
		assertThat(path.getLast()[0]).isEqualTo(network.node("t_a1").lat());
	}

	@Test
	void aReversedSegmentIsWalkedBackwards() {
		SeedRoute northbound = SeedRoutes.byTitle().get("[TEST] T3 Northbound only (direction check)");

		List<double[]> path = SeedRoutes.routePath(northbound, key -> network.straightGeometry(network.segment(key)));

		assertThat(path.getFirst()[0]).isEqualTo(network.node("t_a1").lat());
		assertThat(path.getLast()[0]).isEqualTo(network.node("t_a0").lat());
	}

	@Test
	void aGapBetweenSegmentsIsRejected() {
		// corniche-1 ends at the library; tram-2 starts at Bakos.
		SeedRoute broken = new SeedRoute("Broken", "Broken", "d " + SeedRoutes.SEED_MARKER, "d",
				VehicleType.MICROBUS, new BigDecimal("5.00"), 10,
				List.of(new SegmentUse("corniche-1", false), new SegmentUse("tram-2", false)), State.APPROVED, true);

		assertThatThrownBy(() -> network.validate(List.of(broken))).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("Gap");
	}

	@Test
	void theExcludedFixturesCoverEveryReasonARouteStaysOutOfTheGraph() {
		SeedRoute archived = SeedRoutes.byTitle().get("[TEST] T6 Archived route (must not appear)");
		SeedRoute underReview = SeedRoutes.byTitle().get("[TEST] T7 Under review (must not appear)");
		SeedRoute unmatched = SeedRoutes.byTitle()
				.get("[TEST] T12 Approved but not matched (must not appear in the graph)");

		assertThat(archived.state()).isEqualTo(State.ARCHIVED);
		assertThat(archived.matched()).isTrue(); // matched, so only the archive flag keeps it out
		assertThat(underReview.state()).isEqualTo(State.UNDER_REVIEW);
		assertThat(unmatched.state()).isEqualTo(State.APPROVED);
		assertThat(unmatched.matched()).isFalse(); // approved, so only the missing match keeps it out
	}
}
