package com.sweetpotato.anywherewithyou.routing.repository;

import java.math.BigDecimal;

public interface DirectJourneyCandidate {
	Long getRevisionId();

	String getTitleEn();

	String getTitleAr();

	String getVehicleCode();

	String getVehicleNameEn();

	String getVehicleNameAr();

	String getVehicleColor();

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

	/** GeoJSON LineString of the part of the route between boarding and alighting. */
	String getRideGeometry();
}