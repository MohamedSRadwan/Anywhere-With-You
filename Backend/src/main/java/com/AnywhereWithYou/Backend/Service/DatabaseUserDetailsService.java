package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import com.AnywhereWithYou.Backend.repos.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Primary
@Transactional(readOnly = true)
public class DatabaseUserDetailsService implements UserDetailsService{
    UserRepository userRepository ;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User getUserDetailsByEmail(String email) {
        return userRepository.findByEmail(normalizeEmail(email)).orElseThrow();
    }

    @Override
    public boolean doesUserExist(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    @Override
    @Transactional
    public User createUser(String email, String username, String hashedPassword, Role role) {
        return createUser(email, username, hashedPassword, role,
                AuthenticationProvider.LOCAL, Language.ENGLISH);
    }

    @Override
    @Transactional
    public User createUser(String email, String username, String hashedPassword, Role role, AuthenticationProvider authenticationProvider, Language preferredLanguage) {
        var moment = Instant.now() ;
        User user = new User(null,
                normalizeEmail(email),
                username,
                hashedPassword,
                authenticationProvider,
                preferredLanguage,
                role,
                Status.ACTIVATED,
                moment,
                moment
                ) ;
        return userRepository.save(user) ;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

}
