package com.AnywhereWithYou.Backend.DTO;

import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(@Size(min=1 , max=100) String username) {
}
