package com.AnywhereWithYou.Backend.DTO;

import com.AnywhereWithYou.Backend.enums.Language;
import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(@Size(min=1 , max=100)String username , Language preferredLanguage) {
}
