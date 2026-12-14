package com.sweetpotato.anywherewithyou.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SignUpDTO {
    private String email;
    private String username;
    private String password;
}
