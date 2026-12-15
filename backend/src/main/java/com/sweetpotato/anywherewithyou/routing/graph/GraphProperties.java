package com.sweetpotato.anywherewithyou.routing.graph;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("routing.graph")
public record GraphProperties(
        @DefaultValue("0.5") double fareToMinutesAlpha,
        @DefaultValue("3.0") double boardingPenaltyBeta,
        @DefaultValue("1.5") double walkPenaltyGamma,
        @DefaultValue("1000.0") double fallbackRadiusMeters,
        @DefaultValue("10") int maxResults,
        @DefaultValue("20") double maxWalkMinutes,
        @DefaultValue("10") int defaultFare) {
}