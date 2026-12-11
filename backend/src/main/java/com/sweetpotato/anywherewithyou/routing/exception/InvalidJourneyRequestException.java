package com.sweetpotato.anywherewithyou.routing.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class InvalidJourneyRequestException extends RuntimeException {
    public InvalidJourneyRequestException(String message) {
        super(message);
    }
}
