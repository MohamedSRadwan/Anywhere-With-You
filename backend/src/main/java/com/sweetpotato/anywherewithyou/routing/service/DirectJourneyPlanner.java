package com.sweetpotato.anywherewithyou.routing.service;


import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.cost.JourneyCostCalculator;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class DirectJourneyPlanner implements JourneyPlanner {
    private final RouteRevisionRepository routeRevisionRepository;
    private final JourneyCostCalculator costCalculator;
    private final CostProperties costProperties;

    public DirectJourneyPlanner(RouteRevisionRepository routeRevisionRepository,
                                JourneyCostCalculator costCalculator,
                                CostProperties costProperties) {
        this.routeRevisionRepository = routeRevisionRepository;
        this.costCalculator = costCalculator;
        this.costProperties = costProperties;
    }

    @Override
    public List<Journey> plan(GeoPoint origin, GeoPoint destination) {
        return routeRevisionRepository.findDirectCandidates(origin.lon(), origin.lat(), destination.lon(), destination.lat(), costProperties.radiusMeters()).
                stream().
                map(candidate -> costCalculator.toJourney(origin, destination, candidate)).
                flatMap(Optional::stream).
                sorted(Comparator.comparingDouble(Journey::totalMinutes)).toList();
    }


}
