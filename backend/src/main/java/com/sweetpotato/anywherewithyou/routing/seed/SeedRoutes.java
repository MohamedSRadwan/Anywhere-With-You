package com.sweetpotato.anywherewithyou.routing.seed;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

/**
 * The data {@link DevRouteSeeder} writes: a small road network and the routes that run on it.
 * No Spring, JPA or JTS in here, so it can be read and tested on its own.
 *
 * <h2>Shape (v2)</h2>
 * The v2 graph does not read a route's {@code path}. It reads the road network
 * ({@code road_nodes}, {@code road_segments}) and, for each approved route, the ordered list of
 * segments it drives ({@code route_revision_segments}). So the seed is built from the bottom up:
 * <ol>
 * <li>{@link SeedNode}: a junction (one {@code road_nodes} row).</li>
 * <li>{@link SeedRoad} and {@link SeedSegment}: a road and its pieces, each piece running between
 * two junctions in road direction.</li>
 * <li>{@link SeedRoute}: a directed route as a list of {@link SegmentUse}. A route that drives a
 * segment against its direction sets {@code reversed}. The route's {@code path} is the
 * concatenation of those segments, so path and segments always agree.</li>
 * </ol>
 * Routes sharing a segment is the point: that is where transfers happen.
 *
 * <h2>Real lines</h2>
 * Lines, endpoints and fares come from two published sources:
 * <ul>
 * <li>Alexandria Governorate passenger tariff, March 2026: Abu Qir - Victoria, 8.50 EGP.</li>
 * <li>Masrawy, 14 Sep 2026: the five replacement lines while the Raml tram is closed.</li>
 * </ul>
 * Each line runs both ways, so each becomes two routes (a route is directed). The two directions
 * use the same segments, the second one reversed.
 *
 * <h2>What is approximate</h2>
 * <ul>
 * <li>Junctions are Wikipedia coordinates of neighbourhoods and stations, not exact boarding
 * spots.</li>
 * <li>The road network is made of the stretches <em>between those places</em>, not real OSM ways.
 * "Corniche", "Abu Qir Road" and "Tram line" name the corridor each stretch belongs to. Real
 * segments ({@link SeedSegment#snap()}) are snapped to roads by OpenRouteService at seed time and
 * fall back to a straight line when it is unavailable.</li>
 * <li>{@code durationMin} is an estimate (about 20 km/h; 25 km/h for Abu Qir - Victoria).</li>
 * <li>Masrawy says "minibus" and "microbus". The minibus is stored as BUS.</li>
 * </ul>
 *
 * <h2>Test fixtures</h2>
 * Routes whose title starts with {@value #TEST_PREFIX} run on a made-up grid that touches no real
 * line (see {@link #testNetworkNodes()}). Each one checks a single behaviour of the graph search.
 * Expected results are in the comment on {@code testFixtures()}.
 *
 * <h2>Synthetic ids</h2>
 * Every seeded {@code osm_id} / {@code osm_node_id} is at least {@value #SEED_ID_BASE}, a range
 * real OSM ids do not reach. That is how the seeder finds (and can remove) its own rows. Delete
 * them before a real OSM import.
 */
public final class SeedRoutes {

	public static final String TEST_PREFIX = "[TEST] ";

	/** Ends every seeded description. Lets the seeder recognise its own rows. */
	public static final String SEED_MARKER = "Dev seed data.";

	/** Marker of the v1 seed (straight lines, no segments). Kept to recognise old rows. */
	static final String LEGACY_STRAIGHT_PATH_MARKER = "Path is straight segments between known places";

	public static final long SEED_ID_BASE = 9_000_000_000_000_000L;

	public enum State {
		/** Approved, and the route's current revision. The normal case. */
		APPROVED,
		/** Approved, but the route is archived. Must never appear in results. */
		ARCHIVED,
		/** A revision under review and no current revision. Must never appear in results. */
		UNDER_REVIEW
	}

	/** A junction. {@code osmNodeId} is synthetic (see {@link #SEED_ID_BASE}). */
	public record SeedNode(String key, long osmNodeId, String nameEn, String nameAr, double lat, double lon) {
	}

	/** A road. {@code type} is a {@code RoadType} name. */
	public record SeedRoad(String key, long osmId, String nameEn, String nameAr, String type) {
	}

	/**
	 * One piece of a road between two junctions, in road direction. {@code seq} orders the pieces
	 * of one road. {@code via} are optional intermediate points (lat, lon); {@code snap} asks the
	 * seeder to follow real roads between the two junctions.
	 */
	public record SeedSegment(String key, String roadKey, int seq, String fromNode, String toNode, List<double[]> via,
	                          boolean snap) {
	}

	/** A route driving a segment, forwards or against the road direction. Whole segment. */
	public record SegmentUse(String segmentKey, boolean reversed) {
	}

	/**
	 * @param segments the segments driven, in travel order; each must start where the previous one
	 *                 ends
	 * @param matched  whether the seeder writes {@code route_revision_segments} and sets
	 *                 {@code segments_matched_at}. False reproduces a route the graph must ignore.
	 */
	public record SeedRoute(String titleEn, String titleAr, String descriptionEn, String descriptionAr,
	                        VehicleType vehicleType, BigDecimal fare, int durationMin, List<SegmentUse> segments,
	                        State state, boolean matched) {
	}

	/** The road network the routes run on. */
	public record Network(List<SeedNode> nodes, List<SeedRoad> roads, List<SeedSegment> segments) {

		public SeedNode node(String key) {
			return nodes.stream().filter(n -> n.key().equals(key)).findFirst()
					.orElseThrow(() -> new IllegalStateException("Unknown node key: " + key));
		}

		public SeedSegment segment(String key) {
			return segments.stream().filter(s -> s.key().equals(key)).findFirst()
					.orElseThrow(() -> new IllegalStateException("Unknown segment key: " + key));
		}

		/** Junction key where the route starts driving this segment. */
		public String startOf(SegmentUse use) {
			SeedSegment s = segment(use.segmentKey());
			return use.reversed() ? s.toNode() : s.fromNode();
		}

		/** Junction key where the route stops driving this segment. */
		public String endOf(SegmentUse use) {
			SeedSegment s = segment(use.segmentKey());
			return use.reversed() ? s.fromNode() : s.toNode();
		}

		/** Default geometry, (lat, lon) points: the from junction, the via points, the to junction. */
		public List<double[]> straightGeometry(SeedSegment s) {
			List<double[]> points = new ArrayList<>();
			SeedNode from = node(s.fromNode());
			SeedNode to = node(s.toNode());
			points.add(new double[] {from.lat(), from.lon()});
			points.addAll(s.via());
			points.add(new double[] {to.lat(), to.lon()});
			return points;
		}

		/**
		 * Fails fast on a broken seed: duplicate keys or ids, unknown references, a segment that
		 * loops on itself, a route with no segments, or consecutive segments that do not meet.
		 * This mirrors the check approval will make in production.
		 */
		public void validate(List<SeedRoute> routes) {
			requireUnique(nodes.stream().map(SeedNode::key).toList(), "node key");
			requireUnique(nodes.stream().map(SeedNode::osmNodeId).toList(), "osm node id");
			requireUnique(roads.stream().map(SeedRoad::key).toList(), "road key");
			requireUnique(roads.stream().map(SeedRoad::osmId).toList(), "osm road id");
			requireUnique(segments.stream().map(SeedSegment::key).toList(), "segment key");
			requireUnique(segments.stream().map(s -> s.roadKey() + "#" + s.seq()).toList(), "road/seq");
			requireUnique(routes.stream().map(SeedRoute::titleEn).toList(), "route title");

			Set<String> roadKeys = new HashSet<>();
			roads.forEach(r -> roadKeys.add(r.key()));
			for (SeedNode n : nodes) {
				if (n.osmNodeId() < SEED_ID_BASE) {
					throw new IllegalStateException("Node " + n.key() + " is outside the seed id range");
				}
			}
			for (SeedRoad r : roads) {
				if (r.osmId() < SEED_ID_BASE) {
					throw new IllegalStateException("Road " + r.key() + " is outside the seed id range");
				}
			}
			for (SeedSegment s : segments) {
				if (!roadKeys.contains(s.roadKey())) {
					throw new IllegalStateException("Segment " + s.key() + " has unknown road " + s.roadKey());
				}
				node(s.fromNode());
				node(s.toNode());
				if (s.fromNode().equals(s.toNode())) {
					throw new IllegalStateException("Segment " + s.key() + " starts and ends at the same node");
				}
			}
			for (SeedRoute route : routes) {
				if (route.segments().isEmpty()) {
					throw new IllegalStateException("Route has no segments: " + route.titleEn());
				}
				if (route.matched() && route.state() == State.UNDER_REVIEW) {
					throw new IllegalStateException("An under-review route cannot be matched: " + route.titleEn());
				}
				for (int i = 1; i < route.segments().size(); i++) {
					String previousEnd = endOf(route.segments().get(i - 1));
					String nextStart = startOf(route.segments().get(i));
					if (!previousEnd.equals(nextStart)) {
						throw new IllegalStateException("Gap in route '" + route.titleEn() + "' between segment "
								+ route.segments().get(i - 1).segmentKey() + " and " + route.segments().get(i).segmentKey());
					}
				}
			}
		}

		private static void requireUnique(List<?> values, String what) {
			Set<Object> seen = new HashSet<>();
			for (Object v : values) {
				if (!seen.add(v)) {
					throw new IllegalStateException("Duplicate " + what + ": " + v);
				}
			}
		}
	}

	private static final String SRC_MASRAWY = "Source: Masrawy, 14 Sep 2026 (replacement lines while the Raml tram is closed).";
	private static final String SRC_TARIFF = "Source: Alexandria Governorate passenger tariff, March 2026.";
	private static final String CAVEAT = " Runs on the seeded road network: road-following where OpenRouteService was available at seed time,"
			+ " straight between places otherwise. Duration is an estimate. " + SEED_MARKER;
	private static final String CAVEAT_AR = " يسير على شبكة طرق تجريبية: يتبع الطرق عند توفر OpenRouteService وقت التجهيز،"
			+ " وإلا فخط مستقيم بين الأماكن. المدة تقديرية. بيانات تجريبية للتطوير.";

	private static final long NODE_BASE = SEED_ID_BASE;
	private static final long ROAD_BASE = SEED_ID_BASE + 1_000;
	private static final long TEST_NODE_BASE = SEED_ID_BASE + 100_000;
	private static final long TEST_ROAD_BASE = SEED_ID_BASE + 101_000;

	private SeedRoutes() {
	}

	// ---------------------------------------------------------------- network

	// Wikipedia coordinates, decimal degrees.
	private static List<SeedNode> placeNodes() {
		return List.of(
				new SeedNode("raml", NODE_BASE + 1, "Raml Station", "محطة الرمل", 31.201459, 29.901005),
				new SeedNode("library", NODE_BASE + 2, "Bibliotheca Alexandrina", "مكتبة الإسكندرية", 31.20889, 29.90917),
				new SeedNode("stanley", NODE_BASE + 3, "Stanley", "ستانلي", 31.234307, 29.946485),
				new SeedNode("sidi_gaber", NODE_BASE + 4, "Sidi Gaber", "سيدي جابر", 31.219371, 29.942787),
				new SeedNode("bakos", NODE_BASE + 5, "Bakos", "باكوس", 31.235555, 29.957213),
				new SeedNode("victoria", NODE_BASE + 6, "Victoria", "فيكتوريا", 31.248617, 29.969745),
				new SeedNode("sidi_bishr", NODE_BASE + 7, "Sidi Bishr (Midan El-Fasha)", "ميدان الفسحة سيدي بشر",
						31.252066, 29.994464),
				new SeedNode("abu_qir", NODE_BASE + 8, "Abu Qir", "أبو قير", 31.316667, 30.066667));
	}

	private static List<SeedRoad> placeRoads() {
		return List.of(
				new SeedRoad("corniche", ROAD_BASE + 1, "[SEED] Corniche", "[تجريبي] طريق الكورنيش", "PRIMARY"),
				new SeedRoad("abu_qir_road", ROAD_BASE + 2, "[SEED] Abu Qir Road", "[تجريبي] طريق أبو قير", "PRIMARY"),
				new SeedRoad("tram", ROAD_BASE + 3, "[SEED] Tram line corridor", "[تجريبي] مسار الترام", "SECONDARY"));
	}

	private static List<SeedSegment> placeSegments() {
		List<double[]> none = List.of();
		return List.of(
				new SeedSegment("corniche-1", "corniche", 1, "raml", "library", none, true),
				new SeedSegment("corniche-2", "corniche", 2, "library", "stanley", none, true),
				new SeedSegment("corniche-3", "corniche", 3, "stanley", "bakos", none, true),
				new SeedSegment("corniche-4", "corniche", 4, "bakos", "sidi_bishr", none, true),
				new SeedSegment("abu-qir-road-1", "abu_qir_road", 1, "raml", "sidi_gaber", none, true),
				new SeedSegment("abu-qir-road-2", "abu_qir_road", 2, "sidi_gaber", "victoria", none, true),
				new SeedSegment("abu-qir-road-3", "abu_qir_road", 3, "victoria", "abu_qir", none, true),
				new SeedSegment("tram-1", "tram", 1, "sidi_gaber", "bakos", none, true),
				new SeedSegment("tram-2", "tram", 2, "bakos", "victoria", none, true));
	}

	/**
	 * The synthetic grid, all junctions a few km from any real line. North is up.
	 *
	 * <pre>
	 *   A0 (31.19, 29.94)
	 *    |
	 *   MID (31.175, 29.94) ---- E (31.175, 29.96)
	 *    |                        |
	 *   A1 (31.16, 29.94)        SE (31.16, 29.96)
	 * </pre>
	 */
	public static List<SeedNode> testNetworkNodes() {
		return List.of(
				new SeedNode("t_a0", TEST_NODE_BASE + 1, "Test A0", "اختبار A0", 31.1900, 29.9400),
				new SeedNode("t_mid", TEST_NODE_BASE + 2, "Test MID", "اختبار MID", 31.1750, 29.9400),
				new SeedNode("t_a1", TEST_NODE_BASE + 3, "Test A1", "اختبار A1", 31.1600, 29.9400),
				new SeedNode("t_e", TEST_NODE_BASE + 4, "Test E", "اختبار E", 31.1750, 29.9600),
				new SeedNode("t_se", TEST_NODE_BASE + 5, "Test SE", "اختبار SE", 31.1600, 29.9600));
	}

	private static List<SeedRoad> testRoads() {
		return List.of(
				new SeedRoad("t_ns", TEST_ROAD_BASE + 1, "[TEST] North-South corridor", "[اختبار] المحور الشمالي الجنوبي",
						"SECONDARY"),
				new SeedRoad("t_ew", TEST_ROAD_BASE + 2, "[TEST] Cross street", "[اختبار] الشارع العرضي", "SECONDARY"),
				new SeedRoad("t_side", TEST_ROAD_BASE + 3, "[TEST] East side street", "[اختبار] الشارع الشرقي",
						"TERTIARY"));
	}

	private static List<SeedSegment> testSegments() {
		List<double[]> none = List.of();
		return List.of(
				new SeedSegment("t-ns-1", "t_ns", 1, "t_a0", "t_mid", none, false),
				new SeedSegment("t-ns-2", "t_ns", 2, "t_mid", "t_a1", none, false),
				new SeedSegment("t-ew-1", "t_ew", 1, "t_mid", "t_e", none, false),
				new SeedSegment("t-side-1", "t_side", 1, "t_e", "t_se", none, false));
	}

	public static Network network() {
		List<SeedNode> nodes = new ArrayList<>(placeNodes());
		nodes.addAll(testNetworkNodes());
		List<SeedRoad> roads = new ArrayList<>(placeRoads());
		roads.addAll(testRoads());
		List<SeedSegment> segments = new ArrayList<>(placeSegments());
		segments.addAll(testSegments());
		return new Network(List.copyOf(nodes), List.copyOf(roads), List.copyOf(segments));
	}

	// ----------------------------------------------------------------- routes

	private static SegmentUse fwd(String segment) {
		return new SegmentUse(segment, false);
	}

	/** Every route of the seed: the real lines (both ways), then the test fixtures. */
	public static List<SeedRoute> all() {
		Network net = network();
		List<SeedRoute> routes = new ArrayList<>();

		// Masrawy: Midan El-Fasha, Sidi Bishr - Raml Station, via the Corniche. 10 EGP.
		routes.addAll(twoWay(net, List.of(fwd("corniche-1"), fwd("corniche-2"), fwd("corniche-3"), fwd("corniche-4")),
				"Corniche", "طريق الكورنيش", VehicleType.MICROBUS, "10.00", 32, SRC_MASRAWY));
		// Masrawy: Victoria - Raml Station, via Abu Qir Road. 10 EGP.
		routes.addAll(twoWay(net, List.of(fwd("abu-qir-road-1"), fwd("abu-qir-road-2")), "Abu Qir Road",
				"طريق أبو قير", VehicleType.MICROBUS, "10.00", 26, SRC_MASRAWY));
		// Masrawy: Bakos - Raml Station, via the Corniche. Microbus 9, minibus 10.
		routes.addAll(twoWay(net, List.of(fwd("corniche-1"), fwd("corniche-2"), fwd("corniche-3")), "Corniche",
				"طريق الكورنيش", VehicleType.MICROBUS, "9.00", 20, SRC_MASRAWY));
		routes.addAll(twoWay(net, List.of(fwd("corniche-1"), fwd("corniche-2"), fwd("corniche-3")),
				"Corniche, minibus", "طريق الكورنيش، ميني باص", VehicleType.BUS, "10.00", 20, SRC_MASRAWY));
		// Masrawy: Victoria (tram line) - Raml Station. 10 EGP.
		routes.addAll(twoWay(net, List.of(fwd("abu-qir-road-1"), fwd("tram-1"), fwd("tram-2")), "tram line",
				"خط الترام", VehicleType.MICROBUS, "10.00", 26, SRC_MASRAWY));
		// Masrawy: the connector Bakos - Shods - Victoria, 6 EGP flat. Shods is not on the network
		// (no verified coordinate), so the connector drives the tram corridor stretch directly.
		routes.addAll(twoWay(net, List.of(fwd("tram-2")), "connector", "الوصلة", VehicleType.MICROBUS, "6.00", 6,
				SRC_MASRAWY));
		// Official tariff: Abu Qir - Victoria, 8.50 EGP. The road runs Victoria to Abu Qir, so the
		// Abu Qir to Victoria direction is the reversed one.
		routes.addAll(twoWay(net, List.of(new SegmentUse("abu-qir-road-3", true)), "Abu Qir Road", "طريق أبو قير",
				VehicleType.MICROBUS, "8.50", 29, SRC_TARIFF));

		routes.addAll(testFixtures());
		net.validate(routes);
		return List.copyOf(routes);
	}

	/** A line that runs both ways: the route as given, then its reverse. */
	private static List<SeedRoute> twoWay(Network net, List<SegmentUse> forward, String viaEn, String viaAr,
	                                      VehicleType vehicleType, String fare, int minutes, String source) {
		return List.of(directed(net, forward, viaEn, viaAr, vehicleType, fare, minutes, source),
				directed(net, reverse(forward), viaEn, viaAr, vehicleType, fare, minutes, source));
	}

	/** The same stretch driven the other way: segments in reverse order, each flipped. */
	static List<SegmentUse> reverse(List<SegmentUse> uses) {
		List<SegmentUse> back = new ArrayList<>();
		for (SegmentUse use : uses) {
			back.add(new SegmentUse(use.segmentKey(), !use.reversed()));
		}
		Collections.reverse(back);
		return List.copyOf(back);
	}

	private static SeedRoute directed(Network net, List<SegmentUse> uses, String viaEn, String viaAr,
	                                  VehicleType vehicleType, String fare, int minutes, String source) {
		SeedNode from = net.node(net.startOf(uses.getFirst()));
		SeedNode to = net.node(net.endOf(uses.getLast()));
		return new SeedRoute(from.nameEn() + " – " + to.nameEn() + " (" + viaEn + ")",
				from.nameAr() + " - " + to.nameAr() + " (" + viaAr + ")", source + CAVEAT,
				"المصدر: بيانات منشورة." + CAVEAT_AR, vehicleType, new BigDecimal(fare), minutes, uses, State.APPROVED,
				true);
	}

	/**
	 * Synthetic grid (see {@link #testNetworkNodes()}). Results below come from running the real
	 * {@code RoutingGraphBuilder} and {@code IterativePenaltyRouter} on this seed with default
	 * properties and straight-line geometry (wait 5 min, walking 0 m because the points sit on
	 * junctions). Totals are minutes and EGP. Alternatives beyond the first few are omitted.
	 *
	 * <pre>
	 * A0 -> A1  : T1 17.0 (6) | T4 19.0 (5) | T2 25.0 (4)       direct, three vehicles
	 * A1 -> A0  : T3 17.0 only                                   direction check
	 * A0 -> MID : T8 11.0 (3) | T1 11.0 (6) | T4 12.0 | T2 15.0  T8 stops at MID exactly
	 * A0 -> E   : T8+T9 24.0 (7) | T4+T9 25.0 (9) | ... | T10 direct 45.0 (3)
	 *             one transfer at MID beats the slow direct bus; the direct bus is the cheapest
	 * A0 -> SE  : T8+T9+T11 36.0 (11), the only option: two transfers (MID, E), no direct line
	 * MID -> SE : T9+T11 25.0 (8)
	 * E -> A0   : none (nothing runs west or north from E)
	 * never in the graph: T6 (archived), T7 (under review), T12 (approved but not matched)
	 * </pre>
	 */
	private static List<SeedRoute> testFixtures() {
		List<SegmentUse> ns = List.of(fwd("t-ns-1"), fwd("t-ns-2"));
		List<SegmentUse> nsNorthbound = reverse(ns);
		List<SegmentUse> half = List.of(fwd("t-ns-1"));
		List<SegmentUse> eastFeeder = List.of(fwd("t-ew-1"));
		List<SegmentUse> slowDirect = List.of(fwd("t-ns-1"), fwd("t-ew-1"));
		List<SegmentUse> southFeeder = List.of(fwd("t-side-1"));

		// T5 (no duration) is gone: duration_min is NOT NULL, see the migrations.
		return List.of(
				fixture("T1 Southbound microbus", "T1 ميكروباص جنوبًا", VehicleType.MICROBUS, "6.00", 12, ns,
						State.APPROVED, true),
				fixture("T2 Southbound bus, slower and cheaper", "T2 أتوبيس جنوبًا", VehicleType.BUS, "4.00", 20, ns,
						State.APPROVED, true),
				fixture("T3 Northbound only (direction check)", "T3 شمالًا فقط", VehicleType.MICROBUS, "6.00", 12,
						nsNorthbound, State.APPROVED, true),
				fixture("T4 Southbound minivan", "T4 تونايه جنوبًا", VehicleType.MINIVAN, "5.00", 14, ns,
						State.APPROVED, true),
				fixture("T6 Archived route (must not appear)", "T6 خط مؤرشف", VehicleType.MICROBUS, "5.00", 10, ns,
						State.ARCHIVED, true),
				fixture("T7 Under review (must not appear)", "T7 قيد المراجعة", VehicleType.MICROBUS, "5.00", 10, ns,
						State.UNDER_REVIEW, false),
				fixture("T8 Half corridor (near the origin only)", "T8 نصف الطريق", VehicleType.MICROBUS, "3.00", 6,
						half, State.APPROVED, true),
				fixture("T9 Eastbound feeder (transfer at MID)", "T9 خط شرقًا (تبديل عند المنتصف)",
						VehicleType.MICROBUS, "4.00", 8, eastFeeder, State.APPROVED, true),
				fixture("T10 Slow direct bus A0 to E", "T10 أتوبيس مباشر بطيء", VehicleType.BUS, "3.00", 40,
						slowDirect, State.APPROVED, true),
				fixture("T11 Southbound feeder at E (second transfer)", "T11 خط جنوبًا (التبديل الثاني)",
						VehicleType.MINIVAN, "4.00", 7, southFeeder, State.APPROVED, true),
				fixture("T12 Approved but not matched (must not appear in the graph)", "T12 معتمد بدون مطابقة",
						VehicleType.MICROBUS, "5.00", 10, ns, State.APPROVED, false));
	}

	private static SeedRoute fixture(String titleEn, String titleAr, VehicleType vehicleType, String fare, int minutes,
	                                 List<SegmentUse> segments, State state, boolean matched) {
		return new SeedRoute(TEST_PREFIX + titleEn, "[اختبار] " + titleAr,
				"Synthetic test fixture for the graph search. " + SEED_MARKER, "بيانات اختبار للتطوير فقط.",
				vehicleType, new BigDecimal(fare), minutes, segments, state, matched);
	}

	// ------------------------------------------------------------------- path

	/**
	 * The route's path as (lat, lon) points: its segments' geometries joined end to end, each
	 * reversed when the route drives it backwards. The shared junction point between two
	 * neighbours appears once.
	 *
	 * @param geometryOf the geometry of a segment by key, (lat, lon) points in road direction
	 */
	public static List<double[]> routePath(SeedRoute route, Function<String, List<double[]>> geometryOf) {
		List<double[]> path = new ArrayList<>();
		for (SegmentUse use : route.segments()) {
			List<double[]> points = new ArrayList<>(geometryOf.apply(use.segmentKey()));
			if (use.reversed()) {
				Collections.reverse(points);
			}
			for (double[] point : points) {
				if (!path.isEmpty() && sameSpot(path.getLast(), point)) {
					continue;
				}
				path.add(point);
			}
		}
		return path;
	}

	private static boolean sameSpot(double[] a, double[] b) {
		return Math.abs(a[0] - b[0]) < 1e-9 && Math.abs(a[1] - b[1]) < 1e-9;
	}

	/** Routes by title, handy for tests. */
	public static Map<String, SeedRoute> byTitle() {
		Map<String, SeedRoute> map = new HashMap<>();
		for (SeedRoute route : all()) {
			map.put(route.titleEn(), route);
		}
		return map;
	}
}