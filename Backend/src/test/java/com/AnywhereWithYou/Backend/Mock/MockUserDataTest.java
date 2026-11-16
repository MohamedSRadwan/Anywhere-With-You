package com.AnywhereWithYou.Backend.Mock;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MockUserDataTest {

    @Test
    void seededUsersCanBeFoundCaseInsensitively() {
        MockUserData userData = new MockUserData();

        UserDetails user = userData.findByEmail("  DEMO@AWY.LOCAL ");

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
        UserDetails user = new UserDetails(
                " New.User@Example.COM ",
                "new_user",
                "hashed-password",
                RoleEnum.USER);

        UserDetails result = userData.addUser(user);

        assertSame(user, result);
        assertSame(user, userData.findByEmail("new.user@example.com"));
        assertTrue(userData.containsEmail(" NEW.USER@EXAMPLE.COM "));
    }
}