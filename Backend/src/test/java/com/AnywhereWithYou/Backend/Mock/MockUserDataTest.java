package com.AnywhereWithYou.Backend.Mock;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MockUserDataTest {

    @Test
    void seededUsersCanBeFoundCaseInsensitively() {
        MockUserData userData = new MockUserData();

        User user = userData.findByEmail("  DEMO@AWY.LOCAL ");

        assertTrue(userData.containsEmail("DEMO@AWY.LOCAL"));
        assertSame(user, userData.findByEmail("demo@awy.local"));
        assertEquals("demo_user", user.getUsername());
    }

    @Test
    void adminIsNoLongerHardcodedInTheMockData() {
        MockUserData userData = new MockUserData();

        assertFalse(userData.containsEmail("admin@awy.local"));
    }

    @Test
    void addUserNormalizesEmailForLookupAndReplacesExistingUser() {
        MockUserData userData = new MockUserData();
        User user = new User(
                null,
                "New.User@Example.COM",
                "new_user",
                "hashed-password",
                AuthenticationProvider.LOCAL,
                Language.ENGLISH,
                Role.USER,
                Status.ACTIVATED,
                null,
                null);

        User result = userData.addUser(user);

        assertSame(user, result);
        assertSame(user, userData.findByEmail("new.user@example.com"));
        assertTrue(userData.containsEmail(" NEW.USER@EXAMPLE.COM "));
    }
}