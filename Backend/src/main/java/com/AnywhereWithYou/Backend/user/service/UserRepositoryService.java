package com.AnywhereWithYou.Backend.user.service;

import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.user.repository.UserRepository;
import com.AnywhereWithYou.Backend.user.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.user.enums.Role;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Primary
@Service
public class UserRepositoryService implements UserService {

    private final UserRepository userRepository;

    public UserRepositoryService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // TODO: use optional instead of nulls
    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email)).orElse(null);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    @Override
    public User createUser(String email, String username, String hashedPassword, Role role) {
        return createUser(email, username, hashedPassword, role, AuthenticationProvider.LOCAL);
    }

    @Override
    public User createUser(String email, String username, String hashedPassword, Role role,
                           AuthenticationProvider authenticationProvider) {
        return userRepository.save(User.builder()
                .email(normalizeEmail(email))
                .name(username)
                .hashedPassword(hashedPassword)
                .authenticationProvider(authenticationProvider)
                .role(role)
                .build());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
