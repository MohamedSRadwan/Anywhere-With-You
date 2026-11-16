package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;

public interface UserDetailsService {
    UserDetails getUserDetailsByEmail(String email);

    boolean doesUserExist(String email);

    UserDetails createUser(String email, String username, String hashedPassword , RoleEnum role);
}
