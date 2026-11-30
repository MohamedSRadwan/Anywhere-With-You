package com.sweetpotato.anywherewithyou.user.dto;

import com.sweetpotato.anywherewithyou.user.entity.User;

public record ProfileDTO(String name, String email) {
    public static ProfileDTO from(User user) {
        return new ProfileDTO(
                user.getName(),
                user.getEmail()
        );
    }
}
