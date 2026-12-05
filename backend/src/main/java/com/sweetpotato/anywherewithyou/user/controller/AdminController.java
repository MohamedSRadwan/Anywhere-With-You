package com.sweetpotato.anywherewithyou.user.controller;

import com.sweetpotato.anywherewithyou.user.dto.UpdateUserRoleRequest;
import com.sweetpotato.anywherewithyou.user.dto.UpdateUserStatusRequest;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.dto.UserStatisticsDTO;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.service.AdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Validated
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/statistics")
    public ResponseEntity<UserStatisticsDTO> getUsersStatistics() {
        return ResponseEntity.ok(adminService.getUsersStatistics());
    }

    @GetMapping("/users")
    public ResponseEntity<Page<UserDTO>> getUsers(
            @RequestParam(required = false) @Size(min = 2, max = 100) String query,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Page<UserDTO> responseUsers = adminService.searchUsers(query, role, status, page, size);
        return ResponseEntity.ok(responseUsers);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/users/{targetId}/role")
    public ResponseEntity<Void> changeRole(
            @PathVariable UUID targetId,
            @Valid @RequestBody UpdateUserRoleRequest request,
            Authentication auth) {

        UUID callerId = UUID.fromString(auth.getName());

        adminService.changeRole(targetId, request.role(), callerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{targetId}/status")
    public ResponseEntity<Void> changeStatus(
            @PathVariable UUID targetId,
            @Valid @RequestBody UpdateUserStatusRequest request,
            Authentication auth) {

        UUID callerId = UUID.fromString(auth.getName());

        adminService.changeStatus(targetId, request.status(), callerId);
        return ResponseEntity.noContent().build();
    }
}