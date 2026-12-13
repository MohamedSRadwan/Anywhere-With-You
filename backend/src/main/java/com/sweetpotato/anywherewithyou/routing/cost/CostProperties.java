package com.sweetpotato.anywherewithyou.routing.cost;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("routing.cost")
public record CostProperties(@DefaultValue("500") double radiusMeters,
                             @DefaultValue("5") double waitMinutes,
                             @DefaultValue("80") double walkMetersPerMinute,
                             @DefaultValue("1.3") double detourFactor) {
}
