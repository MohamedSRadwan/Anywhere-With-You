package com.sweetpotato.anywherewithyou.osmimport;

public record RoadFlags(RoadType type, boolean walk, boolean ride, boolean oneway,
                        String name, String nameEn, String nameAr) {
}
