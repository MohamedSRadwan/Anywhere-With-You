package com.sweetpotato.anywherewithyou.user.service;

import java.util.Optional;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.UserRole;

public interface UserService {
	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	User createUser(String email, String username, String hashedPassword,
			UserRole role);

	User createUser(String email, String username, String hashedPassword,
			UserRole role, AuthenticationProvider authenticationProvider);
}
