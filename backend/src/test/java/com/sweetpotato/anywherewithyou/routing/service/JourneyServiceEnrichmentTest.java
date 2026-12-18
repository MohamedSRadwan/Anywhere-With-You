package com.sweetpotato.anywherewithyou.routing.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import com.sweetpotato.anywherewithyou.routing.exception.InvalidJourneyRequestException;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.model.Leg;

class JourneyServiceEnrichmentTest {

    private static final GeoPoint A = new GeoPoint(31.20, 29.90);
    private static final GeoPoint B = new GeoPoint(31.22, 29.95);

    private static Journey walk(double minutes) {
        return new Journey(List.of(new Leg.Walk(A, B, minutes)), minutes, BigDecimal.ZERO);
    }

    private static List<Journey> journeys(int count) {
        List<Journey> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            list.add(walk(i));
        }
        return list;
    }

    @Test
    void enrichesTheJourneysThatSurviveTheResultCap() {
        List<List<Journey>> seen = new ArrayList<>();
        JourneyService service = new JourneyService((o, d) -> journeys(15), list -> {
            seen.add(list);
            return list;
        });

        List<Journey> result = service.findJourneys(A, B);

        assertEquals(10, result.size());
        assertEquals(1, seen.size());
        assertEquals(10, seen.getFirst().size(), "no lookups are wasted on journeys that are cut");
    }

    @Test
    void returnsWhatTheEnricherReturns() {
        Journey replaced = walk(99);
        JourneyService service = new JourneyService((o, d) -> journeys(2), list -> List.of(replaced));

        assertEquals(List.of(replaced), service.findJourneys(A, B));
    }

    @Test
    void theOldConstructorSkipsEnrichment() {
        List<Journey> planned = journeys(3);
        JourneyService service = new JourneyService((o, d) -> planned);

        assertEquals(planned, service.findJourneys(A, B));
    }

    @Test
    void invalidCoordinatesNeverReachThePlannerOrEnricher() {
        boolean[] called = {false};
        JourneyService service = new JourneyService((o, d) -> {
            called[0] = true;
            return List.of();
        }, list -> {
            called[0] = true;
            return list;
        });

        assertThrows(InvalidJourneyRequestException.class,
                () -> service.findJourneys(new GeoPoint(91, 0), B));
        assertTrue(!called[0]);
    }
}
