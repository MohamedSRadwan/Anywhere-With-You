package com.sweetpotato.anywherewithyou.user.service;

import java.util.Locale;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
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
	public User createUser(String email, String name, String passwordHash,
			UserRole role) {
		return createUser(email, name, passwordHash, role,
				AuthenticationProvider.LOCAL);
	}

	@Override
	public User createUser(String email, String name, String passwordHash,
			UserRole role, AuthenticationProvider authenticationProvider) {
		User user = User.builder().email(normalizeEmail(email)).name(name)
				.passwordHash(passwordHash)
				.authenticationProvider(authenticationProvider).role(role)
				.status(UserStatus.ACTIVATED).build();
		return userRepository.save(user);
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
