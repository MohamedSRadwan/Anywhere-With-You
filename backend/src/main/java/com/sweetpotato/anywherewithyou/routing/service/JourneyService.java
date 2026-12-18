package com.sweetpotato.anywherewithyou.routing.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;


@Service
public class JourneyService {
    private static final int MAX_RESULTS = 10; // TODO: move to config

    private final JourneyPlanner planner;
    private final JourneyEnricher enricher;

    /**
     * For callers that need only the planned journeys (no landmarks or
     * gestures).
     */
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
        requireValid("origin", origin);
        requireValid("destination", destination);

        List<Journey> planned = planner.plan(origin, destination).stream()
                .limit(MAX_RESULTS).toList();
        return enricher.enrich(planned);
    }

    private static void requireValid(String name, GeoPoint point) {
        // Written as a negation so that NaN fails too.
        if (!(point.lat() >= -90 && point.lat() <= 90))
            throw new InvalidJourneyRequestException(
                    name + " latitude must be between -90 and 90 but was "
                            + point.lat());


        if (!(point.lon() >= -180 && point.lon() <= 180))
            throw new InvalidJourneyRequestException(
                    name + " longitude must be between -180 and 180 but was "
                            + point.lon());

    }
}
