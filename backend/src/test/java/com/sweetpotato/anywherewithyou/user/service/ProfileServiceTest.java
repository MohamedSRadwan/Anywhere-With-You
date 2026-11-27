package com.sweetpotato.anywherewithyou.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.sweetpotato.anywherewithyou.user.dto.ProfileDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateProfileDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.exception.UserNotFoundException;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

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
            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.getProfile(EMAIL);

            assertEquals("user", dto.username());
            assertEquals(EMAIL, dto.email());
        }

        @Test
        void throwsWhenUserMissing() {
            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class,
                    () -> profileService.getProfile(EMAIL));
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

            assertThrows(UserNotFoundException.class,
                    () -> profileService.getProfile(id));
        }
    }

    @Nested
    class UpdateProfileByEmail {

        @Test
        void updatesUsernameAndTrimsWhitespace() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.updateProfile(EMAIL,
                    new UpdateProfileDTO("  new_name  "));

            verify(user).setName("new_name");
            assertEquals("user", dto.username());
        }

        @Test
        void skipsUpdateWhenUsernameIsNull() {
            stubUserGetters();
            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.updateProfile(EMAIL,
                    new UpdateProfileDTO(null));

            verify(user, never()).setName(any());
            assertEquals("user", dto.username());
        }

        @Test
        void throwsWhenUserMissing() {
            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, () -> profileService
                    .updateProfile(EMAIL, new UpdateProfileDTO("name")));
        }
    }

    @Nested
    class UpdateProfileById {

        @Test
        void updatesUsernameAndTrimsWhitespace() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.updateProfile(id,
                    new UpdateProfileDTO("  new_name  "));

            verify(user).setName("new_name");
            assertEquals("user", dto.username());
        }

        @Test
        void skipsUpdateWhenUsernameIsNull() {
            UUID id = UUID.randomUUID();
            stubUserGetters();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));

            ProfileDTO dto = profileService.updateProfile(id,
                    new UpdateProfileDTO(null));

            verify(user, never()).setName(any());
            assertEquals("user", dto.username());
        }

        @Test
        void throwsWhenUserMissing() {
            UUID id = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(UserNotFoundException.class, () -> profileService
                    .updateProfile(id, new UpdateProfileDTO("name")));
        }
    }
}
