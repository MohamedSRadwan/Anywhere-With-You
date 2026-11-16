package com.AnywhereWithYou.Backend.Mock;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MockUserData {
    private final Map<String, UserDetails> users = new ConcurrentHashMap<>();

    public MockUserData() {
        addUser(new UserDetails(
                "demo@awy.local",
                "demo_user",
                "$2a$10$5cUAcy.GBnyDFWpjjWjbKeJ5g5qP3I8TqW0v8oC18o.qOTav/tHrO",
                RoleEnum.USER
        ));
//        addUser(new UserDetails(
//                "admin@awy.local",
//                "admin",
//                "$2a$10$5cUAcy.GBnyDFWpjjWjbKeJ5g5qP3I8TqW0v8oC18o.qOTav/tHrO",
//                RoleEnum.ADMIN
//        ));
    }

    public UserDetails findByEmail(String email) {
        return users.get(normalizeEmail(email));
    }

    public boolean containsEmail(String email) {
        return users.containsKey(normalizeEmail(email));
    }

    public UserDetails addUser(UserDetails user) {
        String email = normalizeEmail(user.getEmail());
        users.put(email, user);
        return user;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}