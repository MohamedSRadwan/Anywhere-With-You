package com.sweetpotato.anywherewithyou.user.service;

import java.util.Objects;
import java.util.UUID;

import com.sweetpotato.anywherewithyou.user.dto.UserStatisticsDTO;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import com.sweetpotato.anywherewithyou.user.repository.specification.UserSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.mapper.UserMapper;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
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
		long activeUsers = userRepository.countByStatus(Status.ACTIVATED);
		long deactivatedUsers = totalUsers - activeUsers;
		long adminUsers = userRepository.countByRole(Role.ADMIN);
		long moderatorUsers = userRepository.countByRole(Role.MODERATOR);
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
			String query, Role role, Status status, int page, int size) {

		Pageable pageable = PageRequest.of(page, size, DEFAULT_USER_SORT);

		Specification<User> spec = Specification.allOf(
				UserSpecifications.hasRole(role),
				UserSpecifications.hasStatus(status),
				UserSpecifications.matchesQuery(query)
		);

		Page<User> usersPage = userRepository.findAll(spec, pageable);
		return usersPage.map(userMapper::toResponse);
	}

	@Transactional
	// change role allowed only for system admins 
	public void changeRole(UUID targetId, Role role, UUID callerId) {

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
	public void changeStatus(UUID targetId, Status status, UUID callerId) {
		
		if (Objects.equals(targetId, callerId)) {
			throw new IllegalArgumentException("You cannot modify your own account status");
		}

		User user = userRepository.findById(targetId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + targetId));

		User caller = userRepository.findById(callerId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + callerId));

		if (caller.getRole() == Role.MODERATOR && user.getRole() == Role.ADMIN) {
			throw new IllegalArgumentException("AS a moderator, you cannot modify admin account status");
		}

		if (user.getStatus() == status) {
			return;
		}

		user.setStatus(status);
	}
}