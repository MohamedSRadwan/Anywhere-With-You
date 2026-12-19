package com.sweetpotato.anywherewithyou.authentication.dto;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String username,
        String email,
        String role) {
}
