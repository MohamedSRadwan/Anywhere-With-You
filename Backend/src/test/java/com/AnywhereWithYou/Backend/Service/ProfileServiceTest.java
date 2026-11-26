package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.user.dto.ProfileDTO;
import com.AnywhereWithYou.Backend.user.dto.UpdateProfileDTO;
import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.exceptions.UserNotFoundException;
import com.AnywhereWithYou.Backend.user.repository.UserRepository;
import com.AnywhereWithYou.Backend.user.service.ProfileService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    private static final String EMAIL = "user@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @InjectMocks
    private ProfileService profileService;

    private void stubUserGetters() {
        when(user.getEmail()).thenReturn(EMAIL);
        when(user.getName()).thenReturn("user");
    }

    @Nested
    class GetProfileByEmail {

        @Test
        void returnsProfileWhenUserExists() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.getProfile(EMAIL);

            assertEquals("user", dto.username());
            assertEquals(EMAIL, dto.email());
        }

        @Test
        void throwsWhenUserMissing() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, () -> profileService.getProfile(EMAIL));
        }
    }

    @Nested
    class GetProfileById {

        @Test
        void returnsProfileWhenUserExists() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.getProfile(id);

            assertEquals("user", dto.username());
            assertEquals(EMAIL, dto.email());
        }

        @Test
        void throwsWhenUserMissing() {
            UUID id = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, () -> profileService.getProfile(id));
        }
    }

    @Nested
    class UpdateProfileByEmail {

        @Test
        void updatesUsernameAndTrimsWhitespace() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("  newName  "));

            verify(user).setName("newName");
        }

        @Test
        void nullUsernameLeavesUsernameUntouched() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO(null));

            verify(user, never()).setName(any());
        }

        @Test
        void nonNullUsernameUpdatesUsername() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("newName"));

            verify(user).setName("newName");
        }

        @Test
        void allNullFieldsChangesNothing() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO(null));

            verify(user, never()).setName(any());
        }

        @Test
        void throwsWhenUserMissing() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class,
                    () -> profileService.updateProfile(EMAIL, new UpdateProfileDTO("x")));
        }

        @Test
        void doesNotCallSaveBecauseTransactionalDirtyCheckingPersists() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("x"));

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    class UpdateProfileById {

        @Test
        void updatesUsernameAndTrimsWhitespace() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            profileService.updateProfile(id, new UpdateProfileDTO("  padded "));

            verify(user).setName("padded");
        }

        @Test
        void nullFieldsAreSkipped() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            profileService.updateProfile(id, new UpdateProfileDTO(null));

            verify(user, never()).setName(any());
        }

        @Test
        void throwsWhenUserMissing() {
            UUID id = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class,
                    () -> profileService.updateProfile(id, new UpdateProfileDTO("x")));
        }
    }
}