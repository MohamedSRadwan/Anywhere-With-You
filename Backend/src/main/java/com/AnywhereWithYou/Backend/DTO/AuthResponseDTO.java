package com.AnywhereWithYou.Backend.DTO;

public record AuthResponseDTO(String token, String username, String email, String role) {
}
