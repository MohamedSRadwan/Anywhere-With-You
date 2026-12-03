package com.sweetpotato.anywherewithyou.user.dto;

import org.locationtech.jts.geom.Coordinate;

import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class FavoritePlaceDTO {
    private String id;
    private String name;
    private Coordinate location;
    private FavoritePlaceType type;
}