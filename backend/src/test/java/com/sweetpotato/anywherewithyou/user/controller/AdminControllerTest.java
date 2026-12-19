package com.sweetpotato.anywherewithyou.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.sweetpotato.anywherewithyou.authentication.config.SecurityConfig;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.dto.UserStatisticsDTO;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.service.AdminService;

@WebMvcTest(controllers = AdminController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthFilter.class, SecurityConfig.class}))
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AdminControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AdminService adminService;

    private Authentication authFor(UUID callerId) {
        Authentication auth = mock(Authentication.class);
        willReturn(callerId.toString()).given(auth).getName();
        return auth;
    }

    @Test
    @DisplayName("GET /admin/statistics returns user statistics")
    void getUsersStatisticsReturns200() {
        given(adminService.getUsersStatistics())
                .willReturn(new UserStatisticsDTO(12, 10, 2, 1, 2, 9));

        var result = mvc.get().uri("/admin/statistics").exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.totalUsers").isEqualTo(12);
        assertThat(result).bodyJson().extractingPath("$.activeUsers").isEqualTo(10);
        assertThat(result).bodyJson().extractingPath("$.deactivatedUsers").isEqualTo(2);
        assertThat(result).bodyJson().extractingPath("$.moderatorUsers").isEqualTo(2);
    }

    @Test
    @DisplayName("GET /admin/users forwards filters and pagination to AdminService")
    void getUsersForwardsFiltersAndPagination() {
        UUID id = UUID.randomUUID();
        UserDTO user = UserDTO.builder()
                .id(id)
                .name("Mona Khaled")
                .email("mona@email.com")
                .role("MODERATOR")
                .status("ACTIVATED")
                .build();
        given(adminService.searchUsers("mona", UserRole.MODERATOR, UserStatus.ACTIVATED, 1, 5))
                .willReturn(new PageImpl<>(List.of(user), PageRequest.of(1, 5), 1));

        var result = mvc.get()
                .uri("/admin/users?query=mona&role=MODERATOR&status=ACTIVATED&page=1&size=5")
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.content[0].name")
                .isEqualTo("Mona Khaled");
        then(adminService).should().searchUsers("mona", UserRole.MODERATOR, UserStatus.ACTIVATED, 1, 5);
    }

    @Test
    @DisplayName("GET /admin/users uses default page=0 and size=10")
    void getUsersUsesDefaultPagination() {
        given(adminService.searchUsers(null, null, null, 0, 10))
                .willReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        assertThat(mvc.get().uri("/admin/users")).hasStatusOk();

        then(adminService).should().searchUsers(null, null, null, 0, 10);
    }

    @Test
    @DisplayName("GET /admin/users rejects query shorter than 2 characters without calling service")
    void getUsersRejectsShortQuery() {
        var result = mvc.get().uri("/admin/users?query=a").exchange();

        // ConstraintViolationException currently falls through to GlobalExceptionHandler's 500 handler.
        assertThat(result).hasStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        then(adminService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/role returns 204 and delegates to AdminService")
    void changeRoleReturns204() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();

        var result = mvc.patch()
                .uri("/admin/users/{id}/role", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"MODERATOR\"}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.NO_CONTENT);
        then(adminService).should().changeRole(id, UserRole.MODERATOR, callerId);
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/role returns 400 when role is missing")
    void changeRoleRejectsNullRole() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();

        var result = mvc.patch()
                .uri("/admin/users/{id}/role", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        then(adminService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/role returns 404 when user is not found")
    void changeRoleReturns404WhenMissing() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();
        willThrow(new ResourceNotFoundException("User not found: " + id))
                .given(adminService).changeRole(id, UserRole.MODERATOR, callerId);

        var result = mvc.patch()
                .uri("/admin/users/{id}/role", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"MODERATOR\"}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/status returns 204 and delegates to AdminService")
    void changeStatusReturns204() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();

        var result = mvc.patch()
                .uri("/admin/users/{id}/status", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DEACTIVATED\"}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.NO_CONTENT);
        then(adminService).should().changeStatus(id, UserStatus.DEACTIVATED, callerId);
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/status returns 400 when status is missing")
    void changeStatusRejectsNullStatus() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();

        var result = mvc.patch()
                .uri("/admin/users/{id}/status", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        then(adminService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PATCH /admin/users/{id}/status returns 404 when user is not found")
    void changeStatusReturns404WhenMissing() {
        UUID id = UUID.randomUUID();
        UUID callerId = UUID.randomUUID();
        willThrow(new ResourceNotFoundException("User not found: " + id))
                .given(adminService).changeStatus(id, UserStatus.ACTIVATED, callerId);

        var result = mvc.patch()
                .uri("/admin/users/{id}/status", id)
                .principal(authFor(callerId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ACTIVATED\"}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
    }
}
