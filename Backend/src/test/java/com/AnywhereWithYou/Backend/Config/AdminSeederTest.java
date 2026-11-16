package com.AnywhereWithYou.Backend.Config;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import com.AnywhereWithYou.Backend.Service.MockUserDetailsService;
import com.AnywhereWithYou.Backend.Service.UserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminSeederTest {

    private static final String EMAIL = "admin@awy.local";
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "s3cret-pass";

    @Mock
    private UserDetailsService users;

    @Mock
    private PasswordEncoder encoder;

    private AdminSeeder seeder(String password) {
        return new AdminSeeder(users, encoder, EMAIL, USERNAME, password);
    }

    @Test
    void createsAdminWithHashedPasswordWhenMissing() throws Exception {
        when(users.doesUserExist(EMAIL)).thenReturn(false);
        when(encoder.encode(PASSWORD)).thenReturn("hashed-password");

        seeder(PASSWORD).run(null);

        verify(users).createUser(EMAIL, USERNAME, "hashed-password", RoleEnum.ADMIN);
    }

    @Test
    void doesNothingWhenAdminAlreadyExists() throws Exception {
        when(users.doesUserExist(EMAIL)).thenReturn(true);

        seeder(PASSWORD).run(null);

        verify(users, never()).createUser(any(), any(), any(), any());
        verify(encoder, never()).encode(any());
    }

    @Test
    void seededAdminHasAdminRoleAndRealBcryptHash() throws Exception {
        MockUserData data = new MockUserData();
        UserDetailsService realUsers = new MockUserDetailsService(data);
        PasswordEncoder bcrypt = new BCryptPasswordEncoder();
        AdminSeeder realSeeder = new AdminSeeder(realUsers, bcrypt, EMAIL, USERNAME, PASSWORD);

        realSeeder.run(null);

        UserDetails admin = realUsers.getUserDetailsByEmail(EMAIL);
        assertEquals(RoleEnum.ADMIN, admin.getRole());
        assertEquals(USERNAME, admin.getUsername());
        assertNotEquals(PASSWORD, admin.getHashedPassword());
        assertTrue(bcrypt.matches(PASSWORD, admin.getHashedPassword()));
    }

    @Test
    void runningTwiceDoesNotReplaceTheAdmin() throws Exception {
        MockUserData data = new MockUserData();
        UserDetailsService realUsers = new MockUserDetailsService(data);
        AdminSeeder realSeeder =
                new AdminSeeder(realUsers, new BCryptPasswordEncoder(), EMAIL, USERNAME, PASSWORD);

        realSeeder.run(null);
        UserDetails first = realUsers.getUserDetailsByEmail(EMAIL);
        realSeeder.run(null);

        assertSame(first, realUsers.getUserDetailsByEmail(EMAIL));
    }
}