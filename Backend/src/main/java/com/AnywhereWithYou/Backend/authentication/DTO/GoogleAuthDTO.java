package com.AnywhereWithYou.Backend.authentication.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@ToString
@Getter
@Setter
public class GoogleAuthDTO {

    private String idToken;

}
