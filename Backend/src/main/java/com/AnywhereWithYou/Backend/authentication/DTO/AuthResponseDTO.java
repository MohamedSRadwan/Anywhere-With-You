package com.AnywhereWithYou.Backend.authentication.DTO;

public record AuthResponseDTO(
        String accessToken,
        String refreshToken,
        String username,
        String email,
        String role) {
}
