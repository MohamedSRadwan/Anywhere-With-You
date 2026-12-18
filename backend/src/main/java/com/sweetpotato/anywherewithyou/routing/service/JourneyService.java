package com.sweetpotato.anywherewithyou.routing.service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;


@Service
public class JourneyService {
    private static final int MAX_RESULTS = 10; // TODO: move to config

    private final JourneyPlanner planner;
    private final JourneyEnricher enricher;

    /** For callers that need only the planned journeys (no landmarks or gestures). */
    public JourneyService(JourneyPlanner planner) {
        this(planner, JourneyEnricher.NONE);
    }

    @Autowired
    public JourneyService(JourneyPlanner planner, JourneyEnricher enricher) {
        this.planner = planner;
        this.enricher = enricher;
    }

    @Transactional(readOnly = true)
    public List<Journey> findJourneys(GeoPoint origin, GeoPoint destination) {
        return findJourneys(origin, destination, null, null);
    }

    /**
     * Plans, filters, limits, and enriches journeys between {@code origin} and {@code destination}.
     * Filtering runs before {@code MAX_RESULTS} limiting so matching journeys are not crowded out.
     */
    @Transactional(readOnly = true)
    public List<Journey> findJourneys(GeoPoint origin, GeoPoint destination,
            Collection<String> vehicleTypes, BigDecimal maxFare) {
        requireValid("origin", origin);
        requireValid("destination", destination);
        requireValidMaxFare(maxFare);

        Set<String> allowedVehicleCodes = normalizeVehicleCodes(vehicleTypes);

        List<Journey> planned = planner.plan(origin, destination).stream()
                .filter(journey -> matchesFilters(journey, allowedVehicleCodes, maxFare))
                .limit(MAX_RESULTS)
                .toList();
        return enricher.enrich(planned);
    }

    /** Trims, drops blank entries, and uppercases vehicle codes for case-insensitive matching. */
    private static Set<String> normalizeVehicleCodes(Collection<String> vehicleTypes) {
        if (vehicleTypes == null || vehicleTypes.isEmpty()) {
            return Set.of();
        }
        return vehicleTypes.stream()
                .filter(code -> code != null && !code.isBlank())
                .map(code -> code.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * A journey matches when its total fare is known and <= {@code maxFare} (if set),
     * and every ride leg uses one of {@code allowedVehicleCodes} (walk legs are always allowed).
     */
    private static boolean matchesFilters(Journey journey, Set<String> allowedVehicleCodes,
            BigDecimal maxFare) {
        if (maxFare != null) {
            if (journey.totalFare() == null || journey.totalFare().compareTo(maxFare) > 0) {
                return false;
            }
        }
        if (!allowedVehicleCodes.isEmpty()) {
            boolean allRidesAllowed = journey.legs().stream()
                    .filter(Leg.Ride.class::isInstance)
                    .map(Leg.Ride.class::cast)
                    .allMatch(ride -> ride.vehicle() != null
                            && ride.vehicle().code() != null
                            && allowedVehicleCodes.contains(
                                    ride.vehicle().code().trim().toUpperCase(Locale.ROOT)));
            if (!allRidesAllowed) {
                return false;
            }
        }
        return true;
    }

    private static void requireValidMaxFare(BigDecimal maxFare) {
        if (maxFare != null && maxFare.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidJourneyRequestException(
                    "maxFare must not be negative but was " + maxFare);
        }
    }

    private static void requireValid(String name, GeoPoint point) {
        // Written as a negation so that NaN fails too.
        if (!(point.lat() >= -90 && point.lat() <= 90))
            throw new InvalidJourneyRequestException(name + " latitude must be between -90 and 90 but was " + point.lat());


        if (!(point.lon() >= -180 && point.lon() <= 180))
            throw new InvalidJourneyRequestException(name + " longitude must be between -180 and 180 but was " + point.lon());

    }
}
