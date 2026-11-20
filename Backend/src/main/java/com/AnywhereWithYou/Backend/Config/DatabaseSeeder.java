package com.AnywhereWithYou.Backend.Config;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.repos.UserRepository;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile({"dev", "default"})
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    private static final String DEV_PASSWORD = "Password123!";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String hash = passwordEncoder.encode(DEV_PASSWORD);

        List<User> seeds = List.of(
                newUser("demo@awy.local", "demo_user", hash, Role.USER, Language.ENGLISH),
                newUser("sara@awy.local", "sara", hash, Role.USER, Language.ENGLISH),
                newUser("omar@awy.local", "omar", hash, Role.USER, Language.ENGLISH)
        );

        List<User> toInsert = seeds.stream()
                .filter(u -> !userRepository.existsByEmail(u.getEmail()))
                .toList();

        userRepository.saveAll(toInsert);
        log.info("Seeded {} mock users (dev password: {})", toInsert.size(), DEV_PASSWORD);
    }

    private User newUser(String email, String username, String hash, Role role, Language lang) {
        return new User(null, email, username, hash,
                AuthenticationProvider.LOCAL, lang, role, Status.ACTIVATED, null, null);
    }
}