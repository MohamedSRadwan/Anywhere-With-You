package com.sweetpotato.anywherewithyou.authentication.dto;

public record AuthResponseDTO(
        String accessToken,
        String refreshToken,
        String username,
        String email,
        String role) {
}
