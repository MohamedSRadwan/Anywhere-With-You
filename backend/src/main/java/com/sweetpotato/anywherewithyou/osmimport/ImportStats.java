package com.sweetpotato.anywherewithyou.osmimport;

import java.util.Map;

public record ImportStats(int waysRead, int waysKept, Map<String, Integer> skippedByReason,
                          Map<RoadType, Integer> segmentsByType, int walkOnlySegments, int rideOnlySegments,
                          int bothSegments, int droppedZeroLengthPieces) {
}
