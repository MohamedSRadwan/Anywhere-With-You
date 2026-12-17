package com.sweetpotato.anywherewithyou.routing.seed;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

/**
 * The routes {@link DevRouteSeeder} inserts. No Spring or JPA in here, so it can be read and
 * tested on its own.
 *
 * <h2>Real lines</h2>
 * Lines, endpoints and fares come from two published sources:
 * <ul>
 * <li>Alexandria Governorate passenger tariff, March 2026 (the official fare table). Used for
 * Abu Qir - Victoria, 8.50 EGP.</li>
 * <li>Masrawy, 14 Sep 2026: the five replacement lines while the Raml tram is closed. Used for
 * Raml - Sidi Bishr (Midan El-Fasha), Raml - Victoria (Abu Qir Road), Raml - Bakos (microbus 9,
 * minibus 10), Raml - Victoria (tram line) and the Bakos - Victoria connector (6 EGP flat).</li>
 * </ul>
 * Each line runs both ways, so each becomes two routes (a route is directed).
 *
 * <h2>What is approximate</h2>
 * <ul>
 * <li>Coordinates are the Wikipedia coordinates of each place. They are centers of
 * neighbourhoods and stations, not exact boarding spots. Sidi Bishr's is the neighbourhood
 * center, so it may sit further east than the Sidi Bishr tram station.</li>
 * <li>The seeder asks OpenRouteService for road-following geometry through these approximate
 * waypoints. The places are neighborhood and station centers, not exact boarding spots.</li>
 * <li>{@code durationMin} is an estimate: path length at 20 km/h (25 km/h for Abu Qir - Victoria).
 * Nobody published a real one.</li>
 * <li>Masrawy says "minibus" and "microbus". The minibus is stored as BUS.</li>
 * </ul>
 *
 * <h2>Test fixtures</h2>
 * Routes whose title starts with {@value #TEST_PREFIX} are synthetic, on a made-up corridor that
 * touches no real line. Each exists to check one behaviour of the direct-journey query. The
 * expected results are in the comment on {@code testFixtures()}.
 */
public final class SeedRoutes {

	public static final String TEST_PREFIX = "[TEST] ";

	/** Start of the synthetic test corridor (lat, lon). A1 is 3.3 km due south of it. */
	public static final double[] TEST_A0 = {31.1900, 29.9400};
	public static final double[] TEST_MID = {31.1750, 29.9400};
	public static final double[] TEST_A1 = {31.1600, 29.9400};

	public enum State {
		/** Approved, and the route's current revision. The normal case. */
		APPROVED,
		/** Approved, but the route is archived. Must never appear in results. */
		ARCHIVED,
		/** A revision under review and no current revision. Must never appear in results. */
		UNDER_REVIEW
	}

	public record Place(String en, String ar, double lat, double lon) {
	}

	public record SeedRoute(String titleEn, String titleAr, String descriptionEn, String descriptionAr,
	                        VehicleType vehicleType, BigDecimal fare, Integer durationMin, double[][] waypoints, State state) {
	}

	// Wikipedia coordinates, decimal degrees.
	static final Place RAML = new Place("Raml Station", "محطة الرمل", 31.201459, 29.901005);
	static final Place LIBRARY = new Place("Bibliotheca Alexandrina", "مكتبة الإسكندرية", 31.20889, 29.90917);
	static final Place STANLEY = new Place("Stanley", "ستانلي", 31.234307, 29.946485);
	static final Place SIDI_GABER = new Place("Sidi Gaber", "سيدي جابر", 31.219371, 29.942787);
	static final Place BAKOS = new Place("Bakos", "باكوس", 31.235555, 29.957213);
	static final Place VICTORIA = new Place("Victoria", "فيكتوريا", 31.248617, 29.969745);
	static final Place SIDI_BISHR = new Place("Sidi Bishr (Midan El-Fasha)", "ميدان الفسحة سيدي بشر", 31.252066,
			29.994464);
	static final Place ABU_QIR = new Place("Abu Qir", "أبو قير", 31.316667, 30.066667);

	private static final String SRC_MASRAWY = "Source: Masrawy, 14 Sep 2026 (replacement lines while the Raml tram is closed).";
	private static final String SRC_TARIFF = "Source: Alexandria Governorate passenger tariff, March 2026.";
	static final String LEGACY_STRAIGHT_PATH_MARKER = "Path is straight segments between known places";
	private static final String CAVEAT = " Path snapped to the road network with OpenRouteService. Duration is an estimate. Dev seed data.";
	private static final String CAVEAT_AR = " تم مطابقة المسار مع شبكة الطرق عبر OpenRouteService، والمدة تقديرية. بيانات تجريبية للتطوير.";

	private SeedRoutes() {
	}

	public static List<SeedRoute> all() {
		List<SeedRoute> routes = new ArrayList<>();

		// Masrawy: Midan El-Fasha, Sidi Bishr - Raml Station, via the Corniche. 10 EGP.
		routes.addAll(twoWay(RAML, SIDI_BISHR, List.of(LIBRARY, STANLEY), "Corniche", "طريق الكورنيش", VehicleType.MICROBUS,
				"10.00", 32, SRC_MASRAWY));
		// Masrawy: Victoria - Raml Station, via Abu Qir Road. 10 EGP.
		routes.addAll(twoWay(RAML, VICTORIA, List.of(SIDI_GABER), "Abu Qir Road", "طريق أبو قير", VehicleType.MICROBUS, "10.00",
				26, SRC_MASRAWY));
		// Masrawy: Bakos - Raml Station, via the Corniche. Microbus 9, minibus 10.
		routes.addAll(twoWay(RAML, BAKOS, List.of(LIBRARY, STANLEY), "Corniche", "طريق الكورنيش", VehicleType.MICROBUS, "9.00",
				20, SRC_MASRAWY));
		routes.addAll(twoWay(RAML, BAKOS, List.of(LIBRARY, STANLEY), "Corniche, minibus", "طريق الكورنيش، ميني باص",
				VehicleType.BUS, "10.00", 20, SRC_MASRAWY));
		// Masrawy: Victoria (tram line) - Raml Station. 10 EGP.
		routes.addAll(twoWay(RAML, VICTORIA, List.of(SIDI_GABER, BAKOS), "tram line", "خط الترام", VehicleType.MICROBUS,
				"10.00", 26, SRC_MASRAWY));
		// Masrawy: the connector Bakos - Shods - Victoria, 6 EGP flat. Shods is not in the path
		// (no verified coordinate), so the path goes straight from Bakos to Victoria.
		routes.addAll(twoWay(BAKOS, VICTORIA, List.of(), "connector", "الوصلة", VehicleType.MICROBUS, "6.00", 6, SRC_MASRAWY));
		// Official tariff: Abu Qir - Victoria, 8.50 EGP.
		routes.addAll(twoWay(ABU_QIR, VICTORIA, List.of(), "Abu Qir Road", "طريق أبو قير", VehicleType.MICROBUS, "8.50", 29,
				SRC_TARIFF));

		routes.addAll(testFixtures());
		return routes;
	}

	/** A line that runs both ways: the route as given, then its reverse. */
	private static List<SeedRoute> twoWay(Place from, Place to, List<Place> via, String viaEn, String viaAr,
	                                      VehicleType vehicleType, String fare, int minutes, String source) {
		List<Place> forward = new ArrayList<>();
		forward.add(from);
		forward.addAll(via);
		forward.add(to);

		List<Place> backward = new ArrayList<>(forward);
		java.util.Collections.reverse(backward);

		return List.of(directed(forward, viaEn, viaAr, vehicleType, fare, minutes, source),
				directed(backward, viaEn, viaAr, vehicleType, fare, minutes, source));
	}

	private static SeedRoute directed(List<Place> places, String viaEn, String viaAr, VehicleType vehicleType, String fare,
	                                  int minutes, String source) {
		Place from = places.get(0);
		Place to = places.get(places.size() - 1);

		double[][] waypoints = new double[places.size()][];
		for (int i = 0; i < places.size(); i++) {
			waypoints[i] = new double[] {places.get(i).lat(), places.get(i).lon()};
		}

		return new SeedRoute(from.en() + " – " + to.en() + " (" + viaEn + ")",
				from.ar() + " - " + to.ar() + " (" + viaAr + ")", source + CAVEAT, "المصدر: بيانات منشورة." + CAVEAT_AR,
				vehicleType, new BigDecimal(fare), minutes, waypoints, State.APPROVED);
	}

	/**
	 * Synthetic corridor from A0 to A1 (3.3 km due south). Expected results, with the default cost
	 * model (wait 5 min, walking 0 m because the points sit on the ends):
	 *
	 * <pre>
	 * A0 -> A1   : T1 17.0 (fare 6) | T4 19.0 (fare 5) | T2 25.0 (fare 4)
	 * A1 -> A0   : T3 17.0 only
	 * A0 -> MID  : T1 11.0 | T8 11.0 | T4 12.0 | T2 15.0
	 * A0 -> Abu Qir : no direct journey
	 * never returned: T6 (archived), T7 (under review)
	 * </pre>
	 */
	private static List<SeedRoute> testFixtures() {
		double[][] southbound = {TEST_A0, TEST_A1};
		double[][] northbound = {TEST_A1, TEST_A0};
		double[][] half = {TEST_A0, TEST_MID};

		return List.of(
				fixture("T1 Southbound microbus", "T1 ميكروباص جنوبًا", VehicleType.MICROBUS, "6.00", 12, southbound, State.APPROVED),
				fixture("T2 Southbound bus, slower and cheaper", "T2 أتوبيس جنوبًا", VehicleType.BUS, "4.00", 20, southbound,
						State.APPROVED),
				fixture("T3 Northbound only (direction check)", "T3 شمالًا فقط", VehicleType.MICROBUS, "6.00", 12, northbound,
						State.APPROVED),
				fixture("T4 Southbound minivan", "T4 تونايه جنوبًا", VehicleType.MINIVAN, "5.00", 14,
						southbound, State.APPROVED),
				fixture("T6 Archived route (must not appear)", "T6 خط مؤرشف", VehicleType.MICROBUS, "5.00", 10, southbound,
						State.ARCHIVED),
				fixture("T7 Under review (must not appear)", "T7 قيد المراجعة", VehicleType.MICROBUS, "5.00", 10, southbound,
						State.UNDER_REVIEW),
				fixture("T8 Half corridor (near the origin only)", "T8 نصف الطريق", VehicleType.MICROBUS, "3.00", 6, half,
						State.APPROVED));
	}

	private static SeedRoute fixture(String titleEn, String titleAr, VehicleType vehicleType, String fare, Integer minutes,
	                                 double[][] waypoints, State state) {
		return new SeedRoute(TEST_PREFIX + titleEn, "[اختبار] " + titleAr,
				"Synthetic test fixture for the direct-journey query. Dev seed data.",
				"بيانات اختبار للتطوير فقط.", vehicleType, fare == null ? null : new BigDecimal(fare), minutes, waypoints,
				state);
	}
}