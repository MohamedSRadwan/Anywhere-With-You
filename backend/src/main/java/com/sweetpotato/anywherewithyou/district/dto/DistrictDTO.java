package com.sweetpotato.anywherewithyou.district.dto;

/**
 * API payload returned by {@code GET /districts} for the frontend district picker.
 */
public record DistrictDTO(
        Long id,
        String code,
        String nameEn,
        String nameAr,
        double latitude,
        double longitude
) {}
