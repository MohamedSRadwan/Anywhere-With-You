package com.sweetpotato.anywherewithyou.shared.config;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class AdminSeederTest {
    private static final String EMAIL = "admin@awy.local";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "s3cret-pass";

    @Mock
    private UserService users;

    @Mock
    private PasswordEncoder encoder;

    private AdminSeeder seeder(String password) {
        return new AdminSeeder(users, encoder, EMAIL, USERNAME, password);
    }

    @Test
    void createsAdminWithHashedPasswordWhenMissing() throws Exception {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(encoder.encode(PASSWORD)).thenReturn("hashed-password");

        seeder(PASSWORD).run(null);

        verify(users).createUser(EMAIL, USERNAME, "hashed-password",
                Role.ADMIN);
    }

    @Test
    void doesNothingWhenAdminAlreadyExists() throws Exception {
        User existing = User.builder().email(EMAIL).name(USERNAME).role(Role.ADMIN).build();
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(existing));

        seeder(PASSWORD).run(null);

        verify(users, never()).createUser(any(), any(), any(), any());
        verify(encoder, never()).encode(any());
    }

    @Test
    void restoresAdminRoleIfExistingAdminRowWasDemoted() throws Exception {
        User existing = User.builder().email(EMAIL).name(USERNAME).role(Role.USER).build();
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(existing));

        seeder(PASSWORD).run(null);

        org.junit.jupiter.api.Assertions.assertEquals(Role.ADMIN, existing.getRole());
        verify(users, never()).createUser(any(), any(), any(), any());
    }

    @Test
    void seededAdminHasAdminRoleAndRealBcryptHash() throws Exception {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());
        PasswordEncoder bcrypt = new BCryptPasswordEncoder();
        AdminSeeder realSeeder =
                new AdminSeeder(users, bcrypt, EMAIL, USERNAME, PASSWORD);

        realSeeder.run(null);

        ArgumentCaptor<String> passwordCaptor =
                ArgumentCaptor.forClass(String.class);
        verify(users).createUser(eq(EMAIL), eq(USERNAME),
                passwordCaptor.capture(), eq(Role.ADMIN));
        String hashedPassword = passwordCaptor.getValue();
        assertNotEquals(PASSWORD, hashedPassword);
        assertTrue(bcrypt.matches(PASSWORD, hashedPassword));
    }

    @Test
    void runningTwiceDoesNotReplaceTheAdmin() throws Exception {
        User existing = User.builder().email(EMAIL).name(USERNAME).role(Role.ADMIN).build();
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty(), Optional.of(existing));

        AdminSeeder seeder = seeder(PASSWORD);
        seeder.run(null);
        seeder.run(null);

        verify(users, times(1)).createUser(any(), any(), any(), any());
    }
}
