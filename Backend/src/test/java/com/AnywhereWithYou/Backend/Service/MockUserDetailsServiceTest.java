package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import com.AnywhereWithYou.Backend.Mock.MockUserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MockUserDetailsServiceTest {

    @Mock
    private MockUserData mockUserData;

    @Test
    void getUserDetailsByEmailDelegatesToDataStore() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        UserDetails user = new UserDetails(
                "user@example.com",
                "test_user",
                "hashed-password",
                RoleEnum.USER);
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
    void createUserCreatesAUserWithUserRoleAndStoresIt() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        UserDetails storedUser = new UserDetails(
                "user@example.com",
                "test_user",
                "hashed-password",
                RoleEnum.USER);
        when(mockUserData.addUser(org.mockito.ArgumentMatchers.any(UserDetails.class)))
                .thenReturn(storedUser);

        UserDetails result = service.createUser(
                "user@example.com",
                "test_user",
                "hashed-password",
                RoleEnum.USER);

        assertSame(storedUser, result);
        verify(mockUserData).addUser(org.mockito.ArgumentMatchers.argThat(user ->
                user.getEmail().equals("user@example.com")
                        && user.getUsername().equals("test_user")
                        && user.getHashedPassword().equals("hashed-password")
                        && user.getRole() == RoleEnum.USER));
    }

    @Test
    void doesUserExistReturnsFalseWhenDataStoreDoesNotContainEmail() {
        UserDetailsService service = new MockUserDetailsService(mockUserData);
        when(mockUserData.containsEmail("missing@example.com")).thenReturn(false);

        assertFalse(service.doesUserExist("missing@example.com"));
    }
}
