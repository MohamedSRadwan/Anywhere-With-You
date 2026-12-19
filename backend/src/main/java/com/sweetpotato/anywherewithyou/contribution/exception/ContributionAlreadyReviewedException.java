package com.sweetpotato.anywherewithyou.contribution.exception;

/** Thrown when a reviewer tries to action a contribution that was already reviewed. */
public class ContributionAlreadyReviewedException extends RuntimeException {
	public ContributionAlreadyReviewedException(String message) {
		super(message);
	}
}
