// com/sweetpotato/anywherewithyou/user/dto/UpdateUserRoleRequest.java
package com.sweetpotato.anywherewithyou.user.dto;

import com.sweetpotato.anywherewithyou.user.enums.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "Role is required") Role role
) {}