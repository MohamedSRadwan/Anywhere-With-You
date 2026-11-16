package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import org.springframework.stereotype.Service;

@Service
public class MockUserDetailsService implements UserDetailsService {
    private final MockUserData mockUserData;

    public MockUserDetailsService(MockUserData mockUserData) {
        this.mockUserData = mockUserData;
    }

    @Override
    public UserDetails getUserDetailsByEmail(String email) {
        return mockUserData.findByEmail(email);
    }

    @Override
    public boolean doesUserExist(String email) {
        return mockUserData.containsEmail(email);
    }

    @Override
    public UserDetails createUser(String email, String username, String hashedPassword, RoleEnum role) {
        UserDetails user = new UserDetails(email, username, hashedPassword, role);
        return mockUserData.addUser(user);
    }
}
