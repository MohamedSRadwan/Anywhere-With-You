package com.AnywhereWithYou.Backend.user.service;

import com.AnywhereWithYou.Backend.user.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.user.enums.Role;
import com.AnywhereWithYou.Backend.user.entity.User;

public interface UserService {
    User findByEmail(String email);

    boolean existsByEmail(String email);

    User createUser(String email, String username, String hashedPassword, Role role);

    User createUser(String email, String username, String hashedPassword, Role role,
                    AuthenticationProvider authenticationProvider);
}
