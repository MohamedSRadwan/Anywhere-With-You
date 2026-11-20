package com.AnywhereWithYou.Backend.DTO;

import com.AnywhereWithYou.Backend.Entity.User;

public record ProfileDTO(String username, String email) {
    public static ProfileDTO from(User user) {
        return new ProfileDTO(
                user.getUsername(),
                user.getEmail()
        );
    }
}
