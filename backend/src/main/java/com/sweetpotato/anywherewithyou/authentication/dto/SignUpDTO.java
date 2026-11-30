package com.sweetpotato.anywherewithyou.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@ToString
@Getter
@Setter
public class SignUpDTO {
    private String email;
    private String username; // nullable for sign in
    private String password;
}
