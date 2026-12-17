package com.sweetpotato.anywherewithyou.routing.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.landmark.LandmarkService;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Landmark;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.repository.RouteGestureRepository;

@Component
public class DatabaseJourneyEnricher implements JourneyEnricher {

    private static final Logger log = LoggerFactory.getLogger(DatabaseJourneyEnricher.class);

    private final LandmarkService landmarks;
    private final RouteGestureRepository gestures;

    public DatabaseJourneyEnricher(LandmarkService landmarks, RouteGestureRepository gestures) {
        this.landmarks = landmarks;
        this.gestures = gestures;
    }

    @Override
    public List<Journey> enrich(List<Journey> journeys) {
        Set<Long> revisionIds = new HashSet<>();
        Set<GeoPoint> points = new HashSet<>();
        for (Journey journey : journeys) {
            for (Leg leg : journey.legs()) {
                if (leg instanceof Leg.Ride ride) {
                    if (ride.revisionId() != null) {
                        revisionIds.add(ride.revisionId());
                    }
                    points.add(ride.board());
                    points.add(ride.alight());
                }
            }
        }
        if (revisionIds.isEmpty() && points.isEmpty()) {
            return journeys;
        }

        Map<Long, Long> gestureByRevision;
        Map<GeoPoint, Landmark> landmarkByPoint;
        try {
            gestureByRevision = gestures.findGestureAssetIds(revisionIds);
            landmarkByPoint = landmarks.nearestAll(points);
        } catch (RuntimeException e) {
            log.warn("Could not add gestures and landmarks; returning journeys without them", e);
            return journeys;
        }

        List<Journey> enriched = new ArrayList<>(journeys.size());
        for (Journey journey : journeys) {
            List<Leg> legs = new ArrayList<>(journey.legs().size());
            for (Leg leg : journey.legs()) {
                legs.add(leg instanceof Leg.Ride ride
                        ? enrich(ride, gestureByRevision, landmarkByPoint)
                        : leg);
            }
            enriched.add(new Journey(List.copyOf(legs), journey.totalMinutes(), journey.totalFare()));
        }
        return List.copyOf(enriched);
    }

    private static Leg.Ride enrich(Leg.Ride ride, Map<Long, Long> gestureByRevision,
                                   Map<GeoPoint, Landmark> landmarkByPoint) {
        Long gesture = ride.revisionId() == null ? null : gestureByRevision.get(ride.revisionId());
        return ride.withGestureAssetId(gesture)
                .withLandmarks(landmarkByPoint.get(ride.board()), landmarkByPoint.get(ride.alight()));
    }
}
