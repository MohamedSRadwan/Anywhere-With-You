package com.sweetpotato.anywherewithyou.user.controller;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.user.dto.ProfileDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateProfileDTO;
import com.sweetpotato.anywherewithyou.user.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {
    private static final String EMAIL = "user@example.com";

    @Mock
    private ProfileService profileService;

    @Mock
    private Authentication authentication;

    private ProfileController controller() {
        return new ProfileController(profileService);
    }

    @Test
    void getProfileReturnsProfileForAuthenticatedUser() {
        ProfileDTO profile = new ProfileDTO("user", EMAIL);
        when(authentication.getName()).thenReturn(EMAIL);
        when(profileService.getProfile(EMAIL)).thenReturn(profile);

        ResponseEntity<ProfileDTO> response =
                controller().getProfile(authentication);

        assertSame(profile, response.getBody());
        verify(profileService).getProfile(EMAIL);
    }

    @Test
    void updateProfileReturnsUpdatedProfileForAuthenticatedUser() {
        UpdateProfileDTO request = new UpdateProfileDTO("new-name");
        ProfileDTO profile = new ProfileDTO("new-name", EMAIL);
        when(authentication.getName()).thenReturn(EMAIL);
        when(profileService.updateProfile(EMAIL, request)).thenReturn(profile);

        ResponseEntity<ProfileDTO> response =
                controller().updateProfile(authentication, request);

        assertSame(profile, response.getBody());
        verify(profileService).updateProfile(EMAIL, request);
    }
}
