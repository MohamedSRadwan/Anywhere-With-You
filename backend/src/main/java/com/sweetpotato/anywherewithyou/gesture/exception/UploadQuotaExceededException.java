package com.sweetpotato.anywherewithyou.gesture.exception;

public class UploadQuotaExceededException extends RuntimeException {
	public UploadQuotaExceededException(String message) {
		super(message);
	}
}
