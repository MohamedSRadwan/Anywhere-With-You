package com.sweetpotato.anywherewithyou.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GoogleAuthDto {
    @NotBlank(message = "Google ID token is required")
    private String idToken;
}