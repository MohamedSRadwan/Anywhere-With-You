package com.sweetpotato.anywherewithyou.routing.repository;

import java.math.BigDecimal;

public interface DirectJourneyCandidate {
	Long getRevisionId();

	BigDecimal getFare();

	Integer getDurationMin();

	Double getBoardFraction();

	Double getAlightFraction();

	Double getBoardLon();

	Double getBoardLat();

	Double getAlightLon();

	Double getAlightLat();

	Double getWalkToBoardMeters();

	Double getWalkFromAlightMeters();
}
