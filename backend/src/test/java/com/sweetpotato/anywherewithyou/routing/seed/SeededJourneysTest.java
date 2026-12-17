package com.sweetpotato.anywherewithyou.routing.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

/**
 * The seed through the real graph builder and router, no database. If these fail after a change
 * to {@link SeedRoutes}, the seed no longer produces the journeys the dev environment promises.
 */
class SeededJourneysTest {

	private static SeedGraphFixture seed;

	@BeforeAll
	static void buildGraph() {
		seed = new SeedGraphFixture();
	}

	@Test
	void loadsOnlyApprovedMatchedRoutes() {
		// 14 real routes + T1 T2 T3 T4 T8 T9 T10 T11. Not T6 (archived), T7 (under review), T12 (unmatched).
		assertThat(seed.graph.routeCount()).isEqualTo(22);
	}

	@Test
	void directRealLine() {
		List<Journey> journeys = seed.plan("raml", "victoria");

		Journey best = journeys.getFirst();
		assertThat(SeedGraphFixture.rides(best).size()).isEqualTo(1);
		assertThat(best.totalMinutes()).isCloseTo(31.0, within(0.1)); // wait 5 + ride 26
		assertThat(best.totalFare()).isEqualByComparingTo("10.00");
	}

	@Test
	void oneTransferOnRealLines() {
		// There is no Raml to Abu Qir line. Raml to Victoria, then Victoria to Abu Qir.
		List<Journey> journeys = seed.plan("raml", "abu_qir");

		Journey best = journeys.getFirst();
		List<Leg.Ride> rides = SeedGraphFixture.rides(best);
		assertThat(rides.size()).isEqualTo(2);
		assertThat(rides.get(0).titleEn()).contains("Victoria");
		assertThat(rides.get(1).titleEn()).startsWith("Victoria");
		assertThat(rides.get(1).titleEn()).contains("Abu Qir");
		assertThat(best.totalMinutes()).isCloseTo(65.0, within(0.1)); // (5 + 26) + (5 + 29)
		assertThat(best.totalFare()).isEqualByComparingTo("18.50");
	}

	@Test
	void transferInTheMiddleOfALine() {
		// Sidi Bishr to Victoria: ride the Corniche line, change at Bakos for the connector.
		List<Journey> journeys = seed.plan("sidi_bishr", "victoria");

		boolean viaConnector = journeys.stream()
				.anyMatch(j -> SeedGraphFixture.rides(j).size() == 2
						&& SeedGraphFixture.rides(j).get(1).titleEn().contains("connector"));
		assertThat(viaConnector).isTrue();
	}

	@Test
	void twoTransfersOnTheTestGrid() {
		List<Journey> journeys = seed.plan("t_a0", "t_se");

		assertThat(journeys.size()).isEqualTo(1);
		List<Leg.Ride> rides = SeedGraphFixture.rides(journeys.getFirst());
		assertThat(rides.size()).isEqualTo(3);
		assertThat(rides.get(1).titleEn()).contains("T9");
		assertThat(rides.get(2).titleEn()).contains("T11");
		assertThat(journeys.getFirst().totalMinutes()).isCloseTo(36.0, within(0.1)); // 3 x wait 5 + 6 + 8 + 7
		assertThat(journeys.getFirst().totalFare()).isEqualByComparingTo("11.00");
	}

	@Test
	void aTransferCanBeatASlowDirectLine() {
		List<Journey> journeys = seed.plan("t_a0", "t_e");

		Journey fastest = journeys.getFirst();
		assertThat(SeedGraphFixture.rides(fastest).size()).isEqualTo(2);

		Journey direct = journeys.stream()
				.filter(j -> SeedGraphFixture.rides(j).size() == 1 && SeedGraphFixture.rides(j).getFirst().titleEn().contains("T10"))
				.findFirst().orElseThrow();
		assertThat(fastest.totalMinutes() < direct.totalMinutes()).isTrue();
		// ...but the direct bus is the cheaper one.
		assertThat(direct.totalFare().compareTo(fastest.totalFare()) < 0).isTrue();
	}

	@Test
	void directionIsRespected() {
		assertThat(seed.plan("t_e", "t_a0")).isEmpty(); // nothing runs west or north from E

		List<Journey> northbound = seed.plan("t_a1", "t_a0");
		assertThat(northbound.size()).isEqualTo(1);
		assertThat(SeedGraphFixture.rides(northbound.getFirst()).getFirst().titleEn()).contains("T3");
	}

	@Test
	void noJourneyBetweenUnconnectedPlaces() {
		assertThat(seed.plan("t_a0", "abu_qir")).isEmpty();
	}

	@Test
	void excludedRoutesNeverAppear() {
		String[][] queries = {{"t_a0", "t_a1"}, {"t_a0", "t_mid"}, {"t_a0", "t_e"}, {"t_a0", "t_se"}, {"t_a1", "t_a0"}};
		for (String[] query : queries) {
			for (Journey journey : seed.plan(query[0], query[1])) {
				for (Leg.Ride ride : SeedGraphFixture.rides(journey)) {
					assertThat(ride.titleEn()).doesNotContain("T6");
					assertThat(ride.titleEn()).doesNotContain("T7");
					assertThat(ride.titleEn()).doesNotContain("T12");
				}
			}
		}
	}
}
