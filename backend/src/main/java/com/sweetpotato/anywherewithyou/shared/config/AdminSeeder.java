package com.sweetpotato.anywherewithyou.shared.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.service.UserService;

@Component
public class AdminSeeder implements ApplicationRunner {
	private final UserService userDetailsService;
	private final PasswordEncoder passwordEncoder;
	private final String email;
	private final String username;
	private final String password;

	public AdminSeeder(UserService userDetailsService,
			PasswordEncoder passwordEncoder,
			@Value("${awy.admin.email}") String email,
			@Value("${awy.admin.username}") String username,
			@Value("${awy.admin.password}") String password) {
		this.userDetailsService = userDetailsService;
		this.passwordEncoder = passwordEncoder;
		this.email = email;
		this.username = username;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) throws Exception {
		var existing = userDetailsService.findByEmail(email);
		if (existing.isPresent()) {
			User admin = existing.get();
			if (admin.getRole() != UserRole.ADMIN) {
				admin.setRole(UserRole.ADMIN);
			}
			return;
		}
		userDetailsService.createUser(email, username,
				passwordEncoder.encode(password), UserRole.ADMIN);
	}
}
