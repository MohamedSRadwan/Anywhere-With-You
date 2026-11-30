package com.sweetpotato.anywherewithyou.user.dto;

import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class FavoritePlaceDTO {
    private String id;
    private String title;
    private String subtitle;
    private FavoritePlaceType type;
}