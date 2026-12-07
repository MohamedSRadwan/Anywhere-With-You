package com.sweetpotato.anywherewithyou.routing.cost;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;
import com.sweetpotato.anywherewithyou.routing.repository.DirectJourneyCandidate;

@Component
public class JourneyCostCalculator {
    private final CostProperties costProperties;

    public JourneyCostCalculator(CostProperties costProperties) {
        this.costProperties = costProperties;
    }

    /**
     * Estimated walking time for a straight-line distance.
     */
    public double walkMinutes(double straightLineMeters) {
        return straightLineMeters * costProperties.detourFactor() / costProperties.walkMetersPerMinute();
    }

    /**
     * Assumes constant speed along the route.
     */
    public double rideMinutes(double boardFraction, double alightFraction, int durationMin) {
        return (alightFraction - boardFraction) * durationMin;
    }

    /**
     * Empty when the route has no duration, since its time cannot be estimated.
     */
    public Optional<Journey> toJourney(GeoPoint origin, GeoPoint destination,
                                       DirectJourneyCandidate c) {
        if (c.getDurationMin() == null) {
            return Optional.empty();
        }

        GeoPoint board = new GeoPoint(c.getBoardLat(), c.getBoardLon());
        GeoPoint alight = new GeoPoint(c.getAlightLat(), c.getAlightLon());

        Leg.Walk first = new Leg.Walk(origin, board, walkMinutes(c.getWalkToBoardMeters()));
        Leg.Ride ride = new Leg.Ride(c.getRevisionId(), board, alight,
                costProperties.waitMinutes(),
                rideMinutes(c.getBoardFraction(), c.getAlightFraction(), c.getDurationMin()),
                c.getFare());
        Leg.Walk last = new Leg.Walk(alight, destination,
                walkMinutes(c.getWalkFromAlightMeters()));

        double total = first.minutes() + ride.waitMinutes() + ride.minutes() + last.minutes();

        return Optional.of(new Journey(List.of(first, ride, last), total, c.getFare()));
    }
}
