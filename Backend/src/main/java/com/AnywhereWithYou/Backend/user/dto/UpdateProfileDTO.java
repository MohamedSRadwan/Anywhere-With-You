package com.AnywhereWithYou.Backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(@NotBlank @Size(min=1 , max=100) String username) {
}
