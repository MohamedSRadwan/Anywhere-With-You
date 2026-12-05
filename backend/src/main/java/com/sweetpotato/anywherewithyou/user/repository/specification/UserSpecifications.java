package com.sweetpotato.anywherewithyou.user.repository.specification;

import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import org.springframework.util.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class UserSpecifications {

    private UserSpecifications() {}

    public static Specification<User> hasRole(UserRole role) {
        if (role == null) {
            return (root, cq, cb) -> null;
        }
        return (root, cq, cb) -> cb.equal(root.get("role"), role);
    }

    public static Specification<User> hasStatus(UserStatus status) {
        if (status == null) {
            return (root, cq, cb) -> null;
        }
        return (root, cq, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<User> matchesQuery(String searchText) {
        if (!StringUtils.hasText(searchText)) {
            return (root, cq, cb) -> null;
        }

        String trimmed = searchText.trim();
        String pattern = "%" + escapeLike(trimmed.toLowerCase(Locale.ROOT)) + "%";

        return (root, cq, cb) -> {
            if (trimmed.contains("@")) {
                return cb.like(cb.lower(root.get("email")), pattern, '!');
            }
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern, '!'),
                    cb.like(cb.lower(root.get("email")), pattern, '!')
            );
        };
    }

    private static String escapeLike(String input) {
        return input
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}