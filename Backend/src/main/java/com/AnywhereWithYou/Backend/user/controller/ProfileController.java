package com.AnywhereWithYou.Backend.user.controller;

import com.AnywhereWithYou.Backend.user.dto.ProfileDTO;
import com.AnywhereWithYou.Backend.user.dto.UpdateProfileDTO;
import com.AnywhereWithYou.Backend.user.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@CrossOrigin(
        originPatterns = {
                "http://localhost:[*]",
                "http://127.0.0.1:[*]"
        }
)

@RestController
@RequestMapping("/users/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<ProfileDTO> getProfile(Authentication auth) {
        return ResponseEntity.ok(profileService.getProfile(auth.getName()));
    }

    @PatchMapping
    public ResponseEntity<ProfileDTO> updateProfile(Authentication auth , @Valid @RequestBody UpdateProfileDTO updateProfileDTO){
        return ResponseEntity.ok(profileService.updateProfile(auth.getName(), updateProfileDTO));
    }
}
