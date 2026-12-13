package com.sweetpotato.anywherewithyou.routing.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;


@Service
public class JourneyService {
    private static final int MAX_RESULTS = 10; // TODO: move to config

    private final JourneyPlanner planner;

    public JourneyService(JourneyPlanner planner) {
        this.planner = planner;
    }

    @Transactional(readOnly = true)
    public List<Journey> findJourneys(GeoPoint origin, GeoPoint destination) {
        requireValid("origin", origin);
        requireValid("destination", destination);

        return planner.plan(origin, destination).stream().limit(MAX_RESULTS).toList();
    }

    private static void requireValid(String name, GeoPoint point) {
        // Written as a negation so that NaN fails too.
        if (!(point.lat() >= -90 && point.lat() <= 90))
            throw new InvalidJourneyRequestException(name + " latitude must be between -90 and 90 but was " + point.lat());


        if (!(point.lon() >= -180 && point.lon() <= 180))
            throw new InvalidJourneyRequestException(name + " longitude must be between -180 and 180 but was " + point.lon());

    }
}
