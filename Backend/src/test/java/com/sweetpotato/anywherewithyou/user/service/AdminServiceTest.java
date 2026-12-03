package com.sweetpotato.anywherewithyou.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.dto.UserStatisticsDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import com.sweetpotato.anywherewithyou.user.mapper.UserMapper;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private User user;

    @InjectMocks
    private AdminService adminService;

    @Nested
    class GetUsersStatistics {

        @Test
        void computesDerivedCountsFromRepository() {
            when(userRepository.count()).thenReturn(12L);
            when(userRepository.countByStatus(Status.ACTIVATED)).thenReturn(10L);
            when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);
            when(userRepository.countByRole(Role.MODERATOR)).thenReturn(2L);

            UserStatisticsDTO stats = adminService.getUsersStatistics();

            assertEquals(12L, stats.totalUsers());
            assertEquals(10L, stats.activeUsers());
            assertEquals(2L, stats.deactivatedUsers());
            assertEquals(1L, stats.adminUsers());
            assertEquals(2L, stats.moderatorUsers());
            assertEquals(9L, stats.normalUsers());
        }

        @Test
        void returnsAllZerosWhenNoUsersExist() {
            when(userRepository.count()).thenReturn(0L);
            when(userRepository.countByStatus(Status.ACTIVATED)).thenReturn(0L);
            when(userRepository.countByRole(Role.ADMIN)).thenReturn(0L);
            when(userRepository.countByRole(Role.MODERATOR)).thenReturn(0L);

            UserStatisticsDTO stats = adminService.getUsersStatistics();

            assertEquals(new UserStatisticsDTO(0, 0, 0, 0, 0, 0), stats);
        }
    }

    @Nested
    class SearchUsers {

        @Test
        @SuppressWarnings("unchecked")
        void queriesRepositoryWithDefaultSortAndMapsResults() {
            UUID id = UUID.randomUUID();
            UserDTO dto = UserDTO.builder()
                    .id(id)
                    .name("Sara Ali")
                    .email("sara@example.com")
                    .role("USER")
                    .status("ACTIVATED")
                    .build();
            Page<User> entityPage = new PageImpl<>(List.of(user));
            when(userRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(entityPage);
            when(userMapper.toResponse(user)).thenReturn(dto);

            Page<UserDTO> result = adminService.searchUsers(
                    "sara", Role.USER, Status.ACTIVATED, 1, 5);

            assertEquals(1, result.getContent().size());
            assertEquals(dto, result.getContent().getFirst());

            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(userRepository).findAll(any(Specification.class), pageableCaptor.capture());
            Pageable pageable = pageableCaptor.getValue();
            assertEquals(1, pageable.getPageNumber());
            assertEquals(5, pageable.getPageSize());
            assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("createdAt").getDirection());
            assertEquals(Sort.Direction.ASC, pageable.getSort().getOrderFor("id").getDirection());
        }
    }

    @Nested
    class ChangeRole {

        @Test
        void updatesRoleWhenDifferent() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(user.getRole()).thenReturn(Role.USER);

            adminService.changeRole(id, Role.MODERATOR, callerId);

            verify(user).setRole(Role.MODERATOR);
        }

        @Test
        void skipsUpdateWhenRoleAlreadyMatches() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(user.getRole()).thenReturn(Role.MODERATOR);

            adminService.changeRole(id, Role.MODERATOR, callerId);

            verify(user, never()).setRole(any());
        }

        @Test
        void throwsWhenUserNotFound() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> adminService.changeRole(id, Role.MODERATOR, callerId));
        }

        @Test
        void throwsWhenChangingOwnRole() {
            String rawId = UUID.randomUUID().toString();
            UUID targetId = UUID.fromString(rawId);
            UUID callerId = UUID.fromString(rawId);

            assertThrows(IllegalArgumentException.class,
                    () -> adminService.changeRole(targetId, Role.MODERATOR, callerId));
            verify(userRepository, never()).findById(any());
        }
    }

    @Nested
    class ChangeStatus {

        @Test
        void updatesStatusWhenDifferent() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            User caller = mock(User.class);
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(userRepository.findById(callerId)).thenReturn(Optional.of(caller));
            when(caller.getRole()).thenReturn(Role.ADMIN);
            when(user.getStatus()).thenReturn(Status.ACTIVATED);

            adminService.changeStatus(id, Status.DEACTIVATED, callerId);

            verify(user).setStatus(Status.DEACTIVATED);
        }

        @Test
        void skipsUpdateWhenStatusAlreadyMatches() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            User caller = mock(User.class);
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(userRepository.findById(callerId)).thenReturn(Optional.of(caller));
            when(caller.getRole()).thenReturn(Role.ADMIN);
            when(user.getStatus()).thenReturn(Status.DEACTIVATED);

            adminService.changeStatus(id, Status.DEACTIVATED, callerId);

            verify(user, never()).setStatus(any());
        }

        @Test
        void throwsWhenUserNotFound() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> adminService.changeStatus(id, Status.DEACTIVATED, callerId));
        }

        @Test
        void throwsWhenChangingOwnStatus() {
            String rawId = UUID.randomUUID().toString();
            UUID targetId = UUID.fromString(rawId);
            UUID callerId = UUID.fromString(rawId);

            assertThrows(IllegalArgumentException.class,
                    () -> adminService.changeStatus(targetId, Status.DEACTIVATED, callerId));
            verify(userRepository, never()).findById(any());
        }

        @Test
        void throwsWhenCallerNotFound() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(userRepository.findById(callerId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> adminService.changeStatus(id, Status.DEACTIVATED, callerId));
        }

        @Test
        void throwsWhenModeratorModifiesAdmin() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            User caller = mock(User.class);
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(userRepository.findById(callerId)).thenReturn(Optional.of(caller));
            when(caller.getRole()).thenReturn(Role.MODERATOR);
            when(user.getRole()).thenReturn(Role.ADMIN);

            assertThrows(IllegalArgumentException.class,
                    () -> adminService.changeStatus(id, Status.DEACTIVATED, callerId));
            verify(user, never()).setStatus(any());
        }

        @Test
        void allowsAdminToDeactivateModerator() {
            UUID id = UUID.randomUUID();
            UUID callerId = UUID.randomUUID();
            User caller = mock(User.class);
            when(userRepository.findById(id)).thenReturn(Optional.of(user));
            when(userRepository.findById(callerId)).thenReturn(Optional.of(caller));
            when(caller.getRole()).thenReturn(Role.ADMIN);
            when(user.getStatus()).thenReturn(Status.ACTIVATED);

            adminService.changeStatus(id, Status.DEACTIVATED, callerId);

            verify(user).setStatus(Status.DEACTIVATED);
        }
    }
}
