package com.sweetpotato.anywherewithyou.user.service;

import java.util.Optional;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.enums.Role;

public interface UserService {
	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	User createUser(String email, String username, String hashedPassword,
			Role role);

	User createUser(String email, String username, String hashedPassword,
			Role role, AuthenticationProvider authenticationProvider);
}
