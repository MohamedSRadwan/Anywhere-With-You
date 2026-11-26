package com.AnywhereWithYou.Backend.user.dto;

import com.AnywhereWithYou.Backend.user.entity.User;

public record ProfileDTO(String username, String email) {
    public static ProfileDTO from(User user) {
        return new ProfileDTO(
                user.getName(),
                user.getEmail()
        );
    }
}
