package com.sweetpotato.anywherewithyou.routing.seed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.graph.GeoMath;
import com.sweetpotato.anywherewithyou.routing.graph.GraphProperties;
import com.sweetpotato.anywherewithyou.routing.graph.QueryGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraph;
import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphBuilder;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.JunctionRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RevisionRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RevisionSegmentRow;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RideData;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.RoadData;
import com.sweetpotato.anywherewithyou.routing.repository.RoutingGraphRepository.SegmentRow;
import com.sweetpotato.anywherewithyou.routing.search.IterativePenaltyRouter;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.Network;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedNode;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedRoute;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SeedSegment;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.SegmentUse;
import com.sweetpotato.anywherewithyou.routing.seed.SeedRoutes.State;

/**
 * The seed as the graph sees it, built in memory with no database: what {@code DevRouteSeeder}
 * writes and {@code RoutingGraphRepository} reads back, using straight-line segment geometry.
 *
 * <p>
 * The same filters as the repository apply: only approved, matched routes whose revision is
 * current and not archived. The search mirrors {@code GraphJourneyPlanner} (normal radius first,
 * then the fallback radius when no ride was found), without its Spring wiring.
 *
 * <p>
 * Real PostGIS lengths differ from the haversine ones used here by a few metres, and real
 * snapped geometry is longer than a straight line, so partial rides differ on a real run. Whole
 * routes keep their stored duration exactly.
 */
final class SeedGraphFixture {

	static final CostProperties COST = costProperties();
	static final GraphProperties GRAPH = graphProperties();

	private final Network network = SeedRoutes.network();
	final RoutingGraph graph;

	SeedGraphFixture() {
		List<SeedRoute> routes = SeedRoutes.all();

		Map<String, Long> nodeIds = new HashMap<>();
		List<JunctionRow> junctions = new ArrayList<>();
		long nextNode = 1;
		for (SeedNode node : network.nodes()) {
			nodeIds.put(node.key(), nextNode);
			junctions.add(new JunctionRow(nextNode, new GeoPoint(node.lat(), node.lon())));
			nextNode++;
		}

		Map<String, Long> segmentIds = new HashMap<>();
		List<SegmentRow> segments = new ArrayList<>();
		long nextSegment = 1;
		for (SeedSegment segment : network.segments()) {
			List<double[]> geometry = network.straightGeometry(segment);
			segmentIds.put(segment.key(), nextSegment);
			segments.add(new SegmentRow(nextSegment, nodeIds.get(segment.fromNode()), nodeIds.get(segment.toNode()),
					(int) Math.round(lengthMeters(geometry)),
					geometry.stream().map(p -> new GeoPoint(p[0], p[1])).toList()));
			nextSegment++;
		}

		List<RevisionRow> revisions = new ArrayList<>();
		Map<Long, List<RevisionSegmentRow>> segmentsByRevision = new HashMap<>();
		long nextRevision = 100;
		for (SeedRoute route : routes) {
			if (route.state() != State.APPROVED || !route.matched()) {
				continue; // archived routes, routes under review and unmatched routes are not loaded
			}
			nextRevision++;
			VehicleInfo vehicle = vehicle(route.vehicleCode());
			List<double[]> path = SeedRoutes.routePath(route, key -> network.straightGeometry(network.segment(key)));
			revisions.add(new RevisionRow(nextRevision, route.titleEn(), route.titleAr(), vehicle.code(),
					vehicle.nameEn(), vehicle.nameAr(), vehicle.color(), route.fare(), route.durationMin(),
					(int) Math.round(lengthMeters(path))));

			List<RevisionSegmentRow> rows = new ArrayList<>();
			for (SegmentUse use : route.segments()) {
				rows.add(new RevisionSegmentRow(nextRevision, segmentIds.get(use.segmentKey()), use.reversed(), 0.0,
						1.0));
			}
			segmentsByRevision.put(nextRevision, rows);
		}

		// build(RoadData, RideData) never touches the repository, so none is needed here.
		this.graph = new RoutingGraphBuilder(null, COST, GRAPH).build(new RoadData(junctions, segments),
				new RideData(revisions, segmentsByRevision));
	}

	GeoPoint point(String nodeKey) {
		SeedNode node = network.node(nodeKey);
		return new GeoPoint(node.lat(), node.lon());
	}

	/** Journeys between two seed junctions, fastest first. */
	List<Journey> plan(String fromNodeKey, String toNodeKey) {
		GeoPoint origin = point(fromNodeKey);
		GeoPoint destination = point(toNodeKey);
		List<Journey> journeys = search(origin, destination, COST.radiusMeters());
		if (!hasRide(journeys) && GRAPH.fallbackRadiusMeters() > COST.radiusMeters()) {
			journeys = search(origin, destination, GRAPH.fallbackRadiusMeters());
		}
		return journeys;
	}

	/** The rides of a journey, in order. */
	static List<Leg.Ride> rides(Journey journey) {
		return journey.legs().stream().filter(Leg.Ride.class::isInstance).map(Leg.Ride.class::cast).toList();
	}

	private List<Journey> search(GeoPoint origin, GeoPoint destination, double radius) {
		QueryGraph query = new QueryGraph(graph, origin, destination, radius, GRAPH.walkPenaltyGamma(), COST);
		return new IterativePenaltyRouter().findJourneys(query, GRAPH.maxResults(), GRAPH.maxWalkMinutes());
	}

	private static boolean hasRide(List<Journey> journeys) {
		return journeys.stream().anyMatch(j -> !rides(j).isEmpty());
	}

	private static double lengthMeters(List<double[]> points) {
		double meters = 0;
		for (int i = 1; i < points.size(); i++) {
			meters += GeoMath.haversineMeters(new GeoPoint(points.get(i - 1)[0], points.get(i - 1)[1]),
					new GeoPoint(points.get(i)[0], points.get(i)[1]));
		}
		return meters;
	}

	private static VehicleInfo vehicle(String code) {
		return switch (code) {
			case "MICROBUS" -> new VehicleInfo("MICROBUS", "Microbus", "مشروع", "#F4B400");
			case "MINIVAN" -> new VehicleInfo("MINIVAN", "Minivan", "تونايه", "#0F9D58");
			case "BUS" -> new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4");
			default -> throw new IllegalArgumentException("Unknown vehicle code: " + code);
		};
	}

	/** Defaults of {@code routing.cost}, named so the positional order cannot be mixed up. */
	private static CostProperties costProperties() {
		double radiusMeters = 500;
		double waitMinutes = 5;
		double walkMetersPerMinute = 80;
		double detourFactor = 1.3;
		return new CostProperties(radiusMeters, waitMinutes, walkMetersPerMinute, detourFactor);
	}

	/** Defaults of {@code routing.graph}. */
	private static GraphProperties graphProperties() {
		double fareToMinutesAlpha = 0.5;
		double boardingPenaltyBeta = 3.0;
		double walkPenaltyGamma = 1.5;
		double fallbackRadiusMeters = 1000.0;
		int maxResults = 10;
		double maxWalkMinutes = 20;
		int defaultFare = 10;
		return new GraphProperties(fareToMinutesAlpha, boardingPenaltyBeta, walkPenaltyGamma, fallbackRadiusMeters,
				maxResults, maxWalkMinutes, defaultFare);
	}
}
