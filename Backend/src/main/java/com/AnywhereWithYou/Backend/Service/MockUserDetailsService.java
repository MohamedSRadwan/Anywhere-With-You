package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import org.springframework.stereotype.Service;

@Service
public class MockUserDetailsService implements UserDetailsService {
    private final MockUserData mockUserData;

    public MockUserDetailsService(MockUserData mockUserData) {
        this.mockUserData = mockUserData;
    }

    @Override
    public User getUserDetailsByEmail(String email) {
        return mockUserData.findByEmail(email);
    }

    @Override
    public boolean doesUserExist(String email) {
        return mockUserData.containsEmail(email);
    }

    @Override
    public User createUser(String email, String username, String hashedPassword, Role role) {
        User user = new User(null, email, username, hashedPassword, AuthenticationProvider.LOCAL, Language.ENGLISH, role, Status.ACTIVATED, null, null);
        return mockUserData.addUser(user);
    }
}
