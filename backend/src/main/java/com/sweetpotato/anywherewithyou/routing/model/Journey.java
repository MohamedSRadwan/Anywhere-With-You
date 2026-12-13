package com.sweetpotato.anywherewithyou.routing.model;

import java.math.BigDecimal;
import java.util.List;

public record Journey(List<Leg> legs, double totalMinutes , BigDecimal totalFare) {
}
