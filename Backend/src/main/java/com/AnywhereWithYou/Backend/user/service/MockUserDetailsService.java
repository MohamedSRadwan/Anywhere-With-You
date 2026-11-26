package com.AnywhereWithYou.Backend.user.service;

import com.AnywhereWithYou.Backend.user.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.user.enums.Role;
import com.AnywhereWithYou.Backend.user.enums.Status;
import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class MockUserDetailsService implements UserService {
    private final MockUserData mockUserData;

    public MockUserDetailsService(MockUserData mockUserData) {
        this.mockUserData = mockUserData;
    }

    @Override
    public User findByEmail(String email) {
        return mockUserData.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return mockUserData.containsEmail(email);
    }

    @Override
    public User createUser(String email, String username, String hashedPassword, Role role) {
        return createUser(email, username, hashedPassword, role, AuthenticationProvider.LOCAL);
    }

    @Override
    public User createUser(String email, String username, String hashedPassword, Role role,
            AuthenticationProvider authenticationProvider) {
        Instant moment = Instant.now();
        User user = new User(null,
                normalizeEmail(email),
                username,
                hashedPassword,
                authenticationProvider,
                role,
                Status.ACTIVATED,
                moment,
                moment);
        return mockUserData.addUser(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
