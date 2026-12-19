package com.sweetpotato.anywherewithyou.routing.service;

import java.util.List;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

/**
 * Adds what riders need to follow the steps (landmarks, gesture pictures) to journeys
 * that a planner has already chosen. Planning never depends on it.
 */
public interface JourneyEnricher {

    /** Leaves journeys exactly as they are. */
    JourneyEnricher NONE = journeys -> journeys;

    List<Journey> enrich(List<Journey> journeys);
}
