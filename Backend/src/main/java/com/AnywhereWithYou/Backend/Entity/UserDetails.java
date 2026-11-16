package com.AnywhereWithYou.Backend.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class UserDetails {
    private String email;
    private String username;
    private String hashedPassword;
    private RoleEnum role;
}