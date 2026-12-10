package com.sweetpotato.anywherewithyou.favoriteplace.dto;

import org.locationtech.jts.geom.Coordinate;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FavoritePlaceDTO {
	private String id;
	private String name;
	private Coordinate location;
}
