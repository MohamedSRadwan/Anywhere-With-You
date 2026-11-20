package com.AnywhereWithYou.Backend.Mock;

import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.Entity.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MockUserData {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public MockUserData() {
        addUser(new User(
                null,
                "demo@awy.local",
                "demo_user",
                "$2a$10$5cUAcy.GBnyDFWpjjWjbKeJ5g5qP3I8TqW0v8oC18o.qOTav/tHrO",
                AuthenticationProvider.LOCAL,
                Role.USER,
                Status.ACTIVATED,
                null,
                null
        ));
//        addUser(new UserDetails(
//                "admin@awy.local",
//                "admin",
//                "$2a$10$5cUAcy.GBnyDFWpjjWjbKeJ5g5qP3I8TqW0v8oC18o.qOTav/tHrO",
//                RoleEnum.ADMIN
//        ));
    }

    public User findByEmail(String email) {
        return users.get(normalizeEmail(email));
    }

    public boolean containsEmail(String email) {
        return users.containsKey(normalizeEmail(email));
    }

    public User addUser(User user) {
        String email = normalizeEmail(user.getEmail());
        users.put(email, user);
        return user;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}