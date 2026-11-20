package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.Repository.UserRepository;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Role;

import org.springframework.stereotype.Service;

import java.util.Locale;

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
                .username(username)
                .hashedPassword(hashedPassword)
                .authenticationProvider(authenticationProvider)
                .role(role)
                .build());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
