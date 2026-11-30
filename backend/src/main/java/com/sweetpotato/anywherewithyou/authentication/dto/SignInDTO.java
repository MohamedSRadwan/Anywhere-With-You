package com.sweetpotato.anywherewithyou.authentication.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@ToString
@Getter
@Setter
public class SignInDTO {
    private String email;
    private String password;
}