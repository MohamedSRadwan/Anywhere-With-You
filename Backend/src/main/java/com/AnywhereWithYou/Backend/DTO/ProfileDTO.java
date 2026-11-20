package com.AnywhereWithYou.Backend.DTO;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.Language;

public record ProfileDTO(String username , String email , Language preferredLanguage) {
    public static ProfileDTO from(User user) {
        return new ProfileDTO(
                user.getEmail(),
                user.getUsername(),
                user.getPreferredLanguage()
        );
    }
}
