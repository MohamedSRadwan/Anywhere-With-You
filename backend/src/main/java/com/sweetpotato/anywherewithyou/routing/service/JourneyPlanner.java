package com.sweetpotato.anywherewithyou.routing.service;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;

import java.util.List;

public interface JourneyPlanner {
    List<Journey> plan(GeoPoint origin, GeoPoint destination);
}
