package com.sweetpotato.anywherewithyou.shared.config;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@Component
@Profile({"dev", "default"})
public class DatabaseSeeder implements CommandLineRunner {
	private static final Logger log =
			LoggerFactory.getLogger(DatabaseSeeder.class);
	private final String DEV_PASSWORD = "Password123";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public DatabaseSeeder(UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		String hash = passwordEncoder.encode(DEV_PASSWORD);

		List<User> seeds =
				List.of(newUser("demo@awy.local", "demo_user", hash, UserRole.USER),
						newUser("sara@awy.local", "sara", hash, UserRole.USER),
						newUser("omar@awy.local", "omar", hash, UserRole.USER));

		List<User> toInsert = seeds.stream()
				.filter(u -> !userRepository.existsByEmail(u.getEmail())).toList();

		userRepository.saveAll(toInsert);
		log.info("Seeded {} mock users (dev password: {})", toInsert.size(),
				DEV_PASSWORD);
	}

	private User newUser(String email, String username, String hash,
			UserRole role) {
		return User.builder().email(email).name(username).passwordHash(hash)
				.authenticationProvider(AuthenticationProvider.LOCAL).role(role)
				.status(UserStatus.ACTIVATED).build();
	}
}
