package com.sweetpotato.anywherewithyou.user.dto.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;

import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class CoordinateValidatorTest {
    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void reportsSpecificLongitudeAndLatitudeRanges() {
        Set<String> messages = getCoordinateViolationMessages(new Coordinate(181, 91));

        assertThat(messages).containsExactlyInAnyOrder(
                "Longitude must be finite and between -180 and 180.",
                "Latitude must be finite and between -90 and 90.");
    }

    @Test
    void reportsNonFiniteLongitudeAndLatitude() {
        Set<String> messages = getCoordinateViolationMessages(
                new Coordinate(Double.NaN, Double.POSITIVE_INFINITY));

        assertThat(messages).containsExactlyInAnyOrder(
                "Longitude must be finite and between -180 and 180.",
                "Latitude must be finite and between -90 and 90.");
    }

    private Set<String> getCoordinateViolationMessages(Coordinate coordinate) {
        CreateFavoritePlaceDTO request =
                new CreateFavoritePlaceDTO("Home", coordinate, FavoritePlaceType.HOME);
        return validator.validate(request).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }
}
