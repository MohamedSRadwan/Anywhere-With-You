package com.sweetpotato.anywherewithyou.routing.service;

import com.sweetpotato.anywherewithyou.routing.cost.CostProperties;
import com.sweetpotato.anywherewithyou.routing.cost.JourneyCostCalculator;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.repository.DirectJourneyCandidate;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DirectJourneyPlannerTest {

    @Mock
    private RouteRevisionRepository repository;

    @Mock
    private JourneyCostCalculator costCalculator;

    private DirectJourneyPlanner planner;

    private final GeoPoint origin = new GeoPoint(31.20, 29.91);      // lat = 31.20, lon = 29.91
    private final GeoPoint destination = new GeoPoint(31.25, 29.95); // lat = 31.25, lon = 29.95

    @BeforeEach
    void setUp() {
        CostProperties properties = new CostProperties(600, 5, 80, 1.3);
        planner = new DirectJourneyPlanner(repository, costCalculator, properties);
    }

    @Test
    void plan_passesLonLatOrderAndConfiguredRadiusToRepository() {
        when(repository.findDirectCandidates(29.91, 31.20, 29.95, 31.25, 600.0))
                .thenReturn(List.of());

        List<Journey> result = planner.plan(origin, destination);

        assertThat(result).isEmpty();
        verify(repository).findDirectCandidates(29.91, 31.20, 29.95, 31.25, 600.0);
        verifyNoInteractions(costCalculator);
    }

    @Test
    void plan_filtersUnestimableCandidatesAndSortsAscendingByTotalMinutes() {
        DirectJourneyCandidate slow = mock(DirectJourneyCandidate.class);
        DirectJourneyCandidate unestimable = mock(DirectJourneyCandidate.class);
        DirectJourneyCandidate medium = mock(DirectJourneyCandidate.class);
        DirectJourneyCandidate fast = mock(DirectJourneyCandidate.class);

        when(repository.findDirectCandidates(29.91, 31.20, 29.95, 31.25, 600.0))
                .thenReturn(List.of(slow, unestimable, medium, fast));

        Journey slowJourney = new Journey(List.of(), 45.0, BigDecimal.TEN);
        Journey mediumJourney = new Journey(List.of(), 27.5, BigDecimal.valueOf(7));
        Journey fastJourney = new Journey(List.of(), 18.0, BigDecimal.valueOf(5));

        when(costCalculator.toJourney(origin, destination, slow)).thenReturn(Optional.of(slowJourney));
        when(costCalculator.toJourney(origin, destination, unestimable)).thenReturn(Optional.empty());
        when(costCalculator.toJourney(origin, destination, medium)).thenReturn(Optional.of(mediumJourney));
        when(costCalculator.toJourney(origin, destination, fast)).thenReturn(Optional.of(fastJourney));

        List<Journey> result = planner.plan(origin, destination);

        assertThat(result).containsExactly(fastJourney, mediumJourney, slowJourney);
    }

    @Test
    void plan_whenAllCandidatesReturnEmpty_returnsEmptyList() {
        DirectJourneyCandidate c1 = mock(DirectJourneyCandidate.class);
        DirectJourneyCandidate c2 = mock(DirectJourneyCandidate.class);

        when(repository.findDirectCandidates(29.91, 31.20, 29.95, 31.25, 600.0))
                .thenReturn(List.of(c1, c2));
        when(costCalculator.toJourney(origin, destination, c1)).thenReturn(Optional.empty());
        when(costCalculator.toJourney(origin, destination, c2)).thenReturn(Optional.empty());

        assertThat(planner.plan(origin, destination)).isEmpty();
    }

    @Test
    void plan_preservesCandidateOrderWhenTotalMinutesTie() {
        DirectJourneyCandidate first = mock(DirectJourneyCandidate.class);
        DirectJourneyCandidate second = mock(DirectJourneyCandidate.class);

        when(repository.findDirectCandidates(29.91, 31.20, 29.95, 31.25, 600.0))
                .thenReturn(List.of(first, second));

        Journey cheaperTie = new Journey(List.of(), 20.0, BigDecimal.valueOf(3));
        Journey pricierTie = new Journey(List.of(), 20.0, BigDecimal.valueOf(8));

        when(costCalculator.toJourney(origin, destination, first)).thenReturn(Optional.of(cheaperTie));
        when(costCalculator.toJourney(origin, destination, second)).thenReturn(Optional.of(pricierTie));

        assertThat(planner.plan(origin, destination)).containsExactly(cheaperTie, pricierTie);
    }
}