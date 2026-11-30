package com.sweetpotato.anywherewithyou.user.service;

import java.util.Locale;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@Primary
@Service
public class UserRepositoryService implements UserService {

	private final UserRepository userRepository;

	public UserRepositoryService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(normalizeEmail(email));
	}

	@Override
	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(normalizeEmail(email));
	}

	@Override
	public User createUser(String email, String username, String hashedPassword,
			Role role) {
		return createUser(email, username, hashedPassword, role,
				AuthenticationProvider.LOCAL);
	}

	@Override
	public User createUser(String email, String username, String hashedPassword,
			Role role, AuthenticationProvider authenticationProvider) {
		return userRepository.save(User.builder().email(normalizeEmail(email))
				.name(username).hashedPassword(hashedPassword)
				.authenticationProvider(authenticationProvider).role(role).build());
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
