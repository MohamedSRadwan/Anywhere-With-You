package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.enums.AuthenticationProvider;
import com.AnywhereWithYou.Backend.enums.Language;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.Entity.User;

public interface UserDetailsService {
    User getUserDetailsByEmail(String email);

    boolean doesUserExist(String email);

    User createUser(String email, String username, String hashedPassword, Role role);

    User createUser(String email, String username, String hashedPassword, Role role,
                    AuthenticationProvider authenticationProvider,
                    Language preferredLanguage);
}
