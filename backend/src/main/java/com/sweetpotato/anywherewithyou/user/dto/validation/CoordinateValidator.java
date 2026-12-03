package com.sweetpotato.anywherewithyou.user.dto.validation;

import org.locationtech.jts.geom.Coordinate;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CoordinateValidator implements ConstraintValidator<ValidCoordinate, Coordinate> {

    @Override
    public boolean isValid(Coordinate coordinate, ConstraintValidatorContext context) {
        if (coordinate == null) {
            return true;
        }

        return Double.isFinite(coordinate.x)
                && coordinate.x >= -180
                && coordinate.x <= 180
                && Double.isFinite(coordinate.y)
                && coordinate.y >= -90
                && coordinate.y <= 90;
    }
}
