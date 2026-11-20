package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.DTO.ProfileDTO;
import com.AnywhereWithYou.Backend.DTO.UpdateProfileDTO;
import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.exceptions.UserNotFoundException;
import com.AnywhereWithYou.Backend.repos.UserRepository;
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
    private static final Language LANG_A = Language.values()[0];
    private static final Language LANG_B = Language.values()[Language.values().length - 1];

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @InjectMocks
    private ProfileService profileService;

    private void stubUserGetters() {
        when(user.getEmail()).thenReturn(EMAIL);
        when(user.getUsername()).thenReturn("user");
        when(user.getPreferredLanguage()).thenReturn(LANG_A);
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
            assertEquals(LANG_A, dto.preferredLanguage());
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
        void updatesBothFieldsAndTrimsUsername() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("  newName  ", LANG_B));

            verify(user).setUsername("newName");
            verify(user).setPreferredLanguage(LANG_B);
        }

        @Test
        void nullUsernameLeavesUsernameUntouched() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO(null, LANG_B));

            verify(user, never()).setUsername(any());
            verify(user).setPreferredLanguage(LANG_B);
        }

        @Test
        void nullLanguageLeavesLanguageUntouched() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("newName", null));

            verify(user).setUsername("newName");
            verify(user, never()).setPreferredLanguage(any());
        }

        @Test
        void allNullFieldsChangesNothing() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO(null, null));

            verify(user, never()).setUsername(any());
            verify(user, never()).setPreferredLanguage(any());
        }

        @Test
        void throwsWhenUserMissing() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class,
                    () -> profileService.updateProfile(EMAIL, new UpdateProfileDTO("x", LANG_A)));
        }

        @Test
        void doesNotCallSaveBecauseTransactionalDirtyCheckingPersists() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            profileService.updateProfile(EMAIL, new UpdateProfileDTO("x", LANG_A));

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    class UpdateProfileById {

        @Test
        void updatesBothFieldsAndTrimsUsername() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            profileService.updateProfile(id, new UpdateProfileDTO("  padded ", LANG_B));

            verify(user).setUsername("padded");
            verify(user).setPreferredLanguage(LANG_B);
        }

        @Test
        void nullFieldsAreSkipped() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            profileService.updateProfile(id, new UpdateProfileDTO(null, null));

            verify(user, never()).setUsername(any());
            verify(user, never()).setPreferredLanguage(any());
        }

        @Test
        void throwsWhenUserMissing() {
            UUID id = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class,
                    () -> profileService.updateProfile(id, new UpdateProfileDTO("x", LANG_A)));
        }
    }
}