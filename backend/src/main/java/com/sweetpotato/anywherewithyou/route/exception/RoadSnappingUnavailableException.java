package com.sweetpotato.anywherewithyou.route.exception;

public class RoadSnappingUnavailableException extends RuntimeException {
	public RoadSnappingUnavailableException(String message) {
		super(message);
	}

	public RoadSnappingUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}
}
