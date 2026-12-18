package com.sweetpotato.anywherewithyou.routing.service;

import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.mapper.GestureMapper;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;


@Service
public class JourneyService {
    private static final int MAX_RESULTS = 10; // TODO: move to config

    private final JourneyPlanner planner;
    private final RouteRevisionRepository routeRevisionRepository;
    private final GestureMapper gestureMapper;

    public JourneyService(JourneyPlanner planner, RouteRevisionRepository routeRevisionRepository,
            GestureMapper gestureMapper) {
        this.planner = planner;
        this.routeRevisionRepository = routeRevisionRepository;
        this.gestureMapper = gestureMapper;
    }

    @Transactional(readOnly = true)
    public List<Journey> findJourneys(GeoPoint origin, GeoPoint destination) {
        requireValid("origin", origin);
        requireValid("destination", destination);

        List<Journey> journeys = planner.plan(origin, destination).stream()
            .limit(MAX_RESULTS).toList();
        List<Long> revisionIds = journeys.stream()
            .flatMap(journey -> journey.legs().stream())
            .filter(Leg.Ride.class::isInstance)
            .map(Leg.Ride.class::cast)
            .map(Leg.Ride::revisionId)
            .distinct()
            .toList();
        if (revisionIds.isEmpty()) {
            return journeys;
        }

        Map<Long, GestureDTO> gesturesByRevisionId = routeRevisionRepository
            .findByIdIn(revisionIds).stream()
            .filter(revision -> revision.getGesture() != null
                && !revision.getGesture().isRemoved())
            .collect(Collectors.toMap(RouteRevision::getId,
                revision -> gestureMapper.toDto(revision.getGesture(), false)));

        return journeys.stream().map(journey -> new Journey(
            journey.legs().stream().map(leg -> {
                if (leg instanceof Leg.Ride ride) {
                return (Leg) new Leg.Ride(ride.revisionId(), ride.titleEn(),
                    ride.titleAr(), ride.vehicleType(), ride.board(),
                    ride.alight(), ride.waitMinutes(), ride.minutes(),
                    ride.fare(), ride.geometry(),
                    gesturesByRevisionId.get(ride.revisionId()));
                }
                return leg;
            }).toList(),
            journey.totalMinutes(), journey.totalFare())).toList();
    }

    private static void requireValid(String name, GeoPoint point) {
        // Written as a negation so that NaN fails too.
        if (!(point.lat() >= -90 && point.lat() <= 90))
            throw new InvalidJourneyRequestException(name + " latitude must be between -90 and 90 but was " + point.lat());


        if (!(point.lon() >= -180 && point.lon() <= 180))
            throw new InvalidJourneyRequestException(name + " longitude must be between -180 and 180 but was " + point.lon());

    }
}
