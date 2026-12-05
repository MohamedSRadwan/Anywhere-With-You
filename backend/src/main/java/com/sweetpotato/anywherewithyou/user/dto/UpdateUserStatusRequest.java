// com/sweetpotato/anywherewithyou/user/dto/UpdateUserStatusRequest.java
package com.sweetpotato.anywherewithyou.user.dto;

import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Status is required") UserStatus status
) {}