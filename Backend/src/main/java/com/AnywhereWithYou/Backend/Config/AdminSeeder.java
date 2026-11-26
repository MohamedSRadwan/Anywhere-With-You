package com.AnywhereWithYou.Backend.Config;

import com.AnywhereWithYou.Backend.user.service.UserService;
import com.AnywhereWithYou.Backend.user.enums.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements ApplicationRunner {
    private final UserService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String username;
    private final String password;

    public AdminSeeder(UserService userDetailsService, PasswordEncoder passwordEncoder,
            @Value("${awy.admin.email}") String email,
            @Value("${awy.admin.username}") String username,
            @Value("${awy.admin.password}") String password) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userDetailsService.existsByEmail(email))
            return;
        userDetailsService.createUser(email, username, passwordEncoder.encode(password), Role.ADMIN);
    }
}
