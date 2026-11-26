package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.user.repository.UserRepository;
import com.AnywhereWithYou.Backend.user.enums.Role;
import com.AnywhereWithYou.Backend.user.service.UserRepositoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryServiceTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void findByEmailNormalizesEmailBeforeQuerying() {
        User user = new User();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        UserRepositoryService service = new UserRepositoryService(userRepository);

        assertSame(user, service.findByEmail("  USER@EXAMPLE.COM "));
        verify(userRepository).findByEmail("user@example.com");
    }

    @Test
    void existsByEmailNormalizesEmailBeforeQuerying() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        UserRepositoryService service = new UserRepositoryService(userRepository);

        assertTrue(service.existsByEmail(" USER@EXAMPLE.COM "));
        verify(userRepository).existsByEmail("user@example.com");
    }

    @Test
    void createUserNormalizesEmailAndPersistsRequestedValues() {
        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        UserRepositoryService service = new UserRepositoryService(userRepository);

        User result = service.createUser(
                " USER@EXAMPLE.COM ", "test_user", "hashed-password", Role.USER);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertSame(result, captor.getValue());
        assertEquals("user@example.com", result.getEmail());
        assertEquals("test_user", result.getName());
        assertEquals("hashed-password", result.getHashedPassword());
        assertEquals(Role.USER, result.getRole());
    }
}
