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

        boolean valid = true;
        if (!Double.isFinite(coordinate.x) || coordinate.x < -180 || coordinate.x > 180) {
            addViolation(context, "Longitude must be finite and between -180 and 180.");
            valid = false;
        }
        if (!Double.isFinite(coordinate.y) || coordinate.y < -90 || coordinate.y > 90) {
            addViolation(context, "Latitude must be finite and between -90 and 90.");
            valid = false;
        }

        return valid;
    }

    private void addViolation(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}
