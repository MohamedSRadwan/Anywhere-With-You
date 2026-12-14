package com.sweetpotato.anywherewithyou.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GoogleAuthDTO {
    private String idToken;
}
