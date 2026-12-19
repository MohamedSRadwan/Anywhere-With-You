package com.sweetpotato.anywherewithyou.district.dto;

import org.locationtech.jts.geom.Coordinate;

/**
 * API payload returned by {@code GET /districts} for the frontend district picker.
 */
public record DistrictDTO(
        Long id,
        String code,
        String nameEn,
        String nameAr,
        Coordinate point
) {}
