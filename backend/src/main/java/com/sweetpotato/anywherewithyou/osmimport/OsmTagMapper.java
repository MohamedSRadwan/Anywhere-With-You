package com.sweetpotato.anywherewithyou.osmimport;

import static com.sweetpotato.anywherewithyou.osmimport.RoadType.*;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class OsmTagMapper {

    private record Base(RoadType type, boolean walk, boolean ride) {
    }

    private static final Set<String> SKIPPED_HIGHWAYS =
            Set.of("platform", "construction", "proposed", "raceway", "elevator");

    private OsmTagMapper() {
    }

    public static String skipReason(Map<String, String> tags) {
        String highway = tags.get("highway");
        if (highway == null) {
            return "no_highway";
        }
        if (SKIPPED_HIGHWAYS.contains(highway)) {
            return highway;
        }
        if ("parking_aisle".equals(tags.get("service"))) {
            return "parking_aisle";
        }
        return null;
    }

    public static Optional<RoadFlags> map(Map<String, String> tags) {
        Base base = base(tags);
        if (base == null) {
            return Optional.empty();
        }
        String foot = tags.get("foot");
        String access = tags.get("access");
        boolean walk = base.walk();
        boolean ride = base.ride();
        if ("no".equals(foot) || ("no".equals(access) && !in(foot, "yes", "designated", "permissive"))) {
            walk = false;
        }
        boolean psv = "yes".equals(tags.get("psv")) || in(tags.get("bus"), "designated", "yes");
        if (!psv && ("no".equals(tags.get("motor_vehicle")) || "no".equals(access))) {
            ride = false;
        }
        if (!walk && !ride) {
            walk = base.walk();
            ride = base.ride();
        }
        if (!walk && !ride) {
            return Optional.empty();
        }
        boolean oneway = in(tags.get("oneway"), "yes", "true", "1", "-1") || "roundabout".equals(tags.get("junction"));
        String nameEn = blankToNull(tags.get("name:en"));
        String nameAr = blankToNull(tags.get("name:ar"));
        String name = blankToNull(tags.get("name"));
        if (name == null) {
            name = nameEn != null ? nameEn : nameAr;
        }
        return Optional.of(new RoadFlags(base.type(), walk, ride, oneway, name, nameEn, nameAr));
    }

    private static Base base(Map<String, String> tags) {
        return switch (tags.getOrDefault("highway", "")) {
            case "motorway", "motorway_link" -> new Base(MOTORWAY, false, true);
            case "trunk", "trunk_link" -> new Base(TRUNK, true, true);
            case "primary", "primary_link" -> new Base(PRIMARY, true, true);
            case "secondary", "secondary_link" -> new Base(SECONDARY, true, true);
            case "tertiary", "tertiary_link" -> new Base(TERTIARY, true, true);
            case "unclassified" -> new Base(UNCLASSIFIED, true, true);
            case "residential" -> new Base(RESIDENTIAL, true, true);
            case "living_street" -> new Base(LIVING_STREET, true, true);
            case "service" -> new Base(SERVICE, true, true);
            case "pedestrian" -> new Base(PEDESTRIAN, true, false);
            case "footway" -> new Base(footwayType(tags), true, false);
            case "path" -> new Base(PATH, true, false);
            case "steps" -> new Base(STEPS, true, false);
            case "cycleway" -> in(tags.get("foot"), "yes", "designated") ? new Base(PATH, true, false) : null;
            default -> null;
        };
    }

    private static RoadType footwayType(Map<String, String> tags) {
        if ("crossing".equals(tags.get("footway")) || (tags.containsKey("crossing") && !"no".equals(tags.get("crossing")))) {
            return CROSSING;
        }
        return "yes".equals(tags.get("bridge")) ? FOOTBRIDGE : FOOTWAY;
    }

    private static boolean in(String value, String... options) {
        return value != null && Arrays.asList(options).contains(value);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
