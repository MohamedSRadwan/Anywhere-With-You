package com.sweetpotato.anywherewithyou.user.service;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.mapper.UserMapper;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AdminService {
	private final UserRepository userRepository;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public Page<UserDTO> findAll(Pageable pageable) {
		return userRepository.findAllBy(pageable);
	}

	@Transactional(readOnly = true)
	public UserDTO findByEmail(String email) {
		User user = userRepository.findByEmail(email).orElseThrow(
				() -> new ResourceNotFoundException("User not found: " + email));

		return userMapper.toResponse(user);
	}

	@Transactional(readOnly = true)
	public Page<UserDTO> findByName(String name, Pageable page) {
		return userRepository.findByNameContainingIgnoreCase(name, page);
	}

	@Transactional
	public boolean changeRole(UUID id, UserRole role) {
		User user = userRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("User not found: " + id));
		if (user.getRole().equals(role)) {
			return false;
		}
		user.setRole(role);
		return true;
	}
}
