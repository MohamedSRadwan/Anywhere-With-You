package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.enums.Status;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MockUserDetailsServiceTest {

    @Mock
    private MockUserData mockUserData;

    private static User user(String email, String username, String password, Role role) {
        return new User(null, email, username, password,
                AuthenticationProvider.LOCAL, Language.ENGLISH,
                role, Status.ACTIVATED, null, null);
    }

    @Test
    void getUserDetailsByEmailDelegatesToDataStore() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        User user = user("user@example.com", "test_user", "hashed-password", Role.USER);
        when(mockUserData.findByEmail("USER@example.com")).thenReturn(user);

        assertSame(user, service.getUserDetailsByEmail("USER@example.com"));
        verify(mockUserData).findByEmail("USER@example.com");
    }

    @Test
    void doesUserExistDelegatesToDataStore() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        when(mockUserData.containsEmail("user@example.com")).thenReturn(true);

        assertTrue(service.doesUserExist("user@example.com"));
        verify(mockUserData).containsEmail("user@example.com");
    }

    @Test
    void createUserStoresAUserWithTheRequestedRole() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        User storedUser = user("user@example.com", "test_user", "hashed-password", Role.USER);
        when(mockUserData.addUser(any(User.class))).thenReturn(storedUser);

        User result = service.createUser("user@example.com", "test_user", "hashed-password", Role.USER);

        assertSame(storedUser, result);
        verify(mockUserData).addUser(argThat(user ->
                user.getEmail().equals("user@example.com")
                        && user.getUsername().equals("test_user")
                        && user.getHashedPassword().equals("hashed-password")
                        && user.getRole() == Role.USER));
    }

    @Test
    void createUserHonoursAdminRole() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        when(mockUserData.addUser(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = service.createUser("admin@awy.local", "admin", "hashed-password", Role.ADMIN);

        assertSame(Role.ADMIN, result.getRole());
        verify(mockUserData).addUser(argThat(user -> user.getRole() == Role.ADMIN));
    }

    @Test
    void doesUserExistReturnsFalseWhenDataStoreDoesNotContainEmail() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        when(mockUserData.containsEmail("missing@example.com")).thenReturn(false);

        assertFalse(service.doesUserExist("missing@example.com"));
    }

    @Test
    void createUserHonoursAuthenticationProviderAndPreferredLanguage() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        when(mockUserData.addUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = service.createUser(
                " GOOGLE@Example.com ",
                "google_user",
                "hashed-password",
                Role.USER,
                AuthenticationProvider.GOOGLE,
                Language.ARABIC);

        assertEquals("google@example.com", result.getEmail());
        assertEquals(AuthenticationProvider.GOOGLE, result.getAuthenticationProvider());
        assertEquals(Language.ARABIC, result.getPreferredLanguage());
        assertEquals(Status.ACTIVATED, result.getStatus());
    }
}