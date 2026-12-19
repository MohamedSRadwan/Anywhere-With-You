package com.sweetpotato.anywherewithyou.routing.model;

public record Landmark(String nameEn, String nameAr, String category, double distanceMeters) {

    public Landmark {
        nameEn = blankToNull(nameEn);
        nameAr = blankToNull(nameAr);
        category = blankToNull(category) == null ? "OTHER" : category.strip();
        if (nameEn == null && nameAr == null) {
            throw new IllegalArgumentException("a landmark needs at least one name");
        }
        if (!(distanceMeters >= 0.0) || Double.isInfinite(distanceMeters)) {
            throw new IllegalArgumentException(
                    "distanceMeters must be finite and not negative but was " + distanceMeters);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
