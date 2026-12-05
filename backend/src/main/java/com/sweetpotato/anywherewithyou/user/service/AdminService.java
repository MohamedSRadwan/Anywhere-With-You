package com.sweetpotato.anywherewithyou.user.service;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.dto.UserStatisticsDTO;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.mapper.UserMapper;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import com.sweetpotato.anywherewithyou.user.repository.specification.UserSpecifications;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AdminService {

	private static final Sort DEFAULT_USER_SORT = Sort.by(
			Sort.Order.desc("createdAt"),
			Sort.Order.asc("id")
	);

	private final UserRepository userRepository;
	private final UserMapper userMapper;

	@Transactional(readOnly = true)
	public UserStatisticsDTO getUsersStatistics() {
		long totalUsers = userRepository.count();
		long activeUsers = userRepository.countByStatus(UserStatus.ACTIVATED);
		long deactivatedUsers = totalUsers - activeUsers;
		long adminUsers = userRepository.countByRole(UserRole.ADMIN);
		long moderatorUsers = userRepository.countByRole(UserRole.MODERATOR);
		long normalUsers = totalUsers - adminUsers - moderatorUsers;

		return new UserStatisticsDTO(
				totalUsers,
				activeUsers,
				deactivatedUsers,
				adminUsers,
				moderatorUsers,
				normalUsers
		);
	}

	@Transactional(readOnly = true)
	public Page<UserDTO> searchUsers(
			String query, UserRole role, UserStatus status, int page, int size) {

		Pageable pageable = PageRequest.of(page, size, DEFAULT_USER_SORT);

		Specification<User> spec = Specification.allOf(
				UserSpecifications.hasRole(role),
				UserSpecifications.hasStatus(status),
				UserSpecifications.matchesQuery(query));

		Page<User> usersPage = userRepository.findAll(spec, pageable);
		return usersPage.map(userMapper::toResponse);
	}

	@Transactional
	public void changeRole(UUID targetId, UserRole role, UUID callerId) {

		if (Objects.equals(targetId, callerId)) {
			throw new IllegalArgumentException("You cannot modify your own account role");
		}

		User user = userRepository.findById(targetId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetId));

		if (user.getRole() == role) {
			return;
		}

		user.setRole(role);
	}

	@Transactional
	public void changeStatus(UUID targetId, UserStatus status, UUID callerId) {

		if (Objects.equals(targetId, callerId)) {
			throw new IllegalArgumentException("You cannot modify your own account status");
		}

		User user = userRepository.findById(targetId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetId));

		User caller = userRepository.findById(callerId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + callerId));

		if (caller.getRole() == UserRole.MODERATOR && user.getRole() == UserRole.ADMIN) {
			throw new IllegalArgumentException("AS a moderator, you cannot modify admin account status");
		}

		if (user.getStatus() == status) {
			return;
		}

		user.setStatus(status);
	}
}