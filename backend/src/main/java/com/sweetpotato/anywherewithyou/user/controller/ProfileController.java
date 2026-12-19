package com.sweetpotato.anywherewithyou.user.controller;

import com.sweetpotato.anywherewithyou.user.dto.ProfileDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateProfileDTO;
import com.sweetpotato.anywherewithyou.user.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/users/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ProfileDTO> getProfile(Authentication auth) {
        return ResponseEntity.ok(profileService.getProfile(UUID.fromString(auth.getName())));
    }

    @PatchMapping
    public ResponseEntity<ProfileDTO> updateProfile(Authentication auth , @Valid @RequestBody UpdateProfileDTO updateProfileDTO){
        return ResponseEntity.ok(profileService.updateProfile(UUID.fromString(auth.getName()), updateProfileDTO));
    }
}
