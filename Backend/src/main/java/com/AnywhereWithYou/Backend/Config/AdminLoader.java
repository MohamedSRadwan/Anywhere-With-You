package com.AnywhereWithYou.Backend.Config;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Service.UserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminLoader implements ApplicationRunner {
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String username;
    private final String password;

    public AdminLoader(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder,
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
        if (userDetailsService.doesUserExist(email)) return;
        userDetailsService.createUser(email, username, passwordEncoder.encode(password), RoleEnum.ADMIN) ;
    }
}
