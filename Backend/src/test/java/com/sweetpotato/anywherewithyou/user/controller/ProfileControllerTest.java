package com.sweetpotato.anywherewithyou.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.sweetpotato.anywherewithyou.authentication.config.SecurityConfig;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.user.dto.ProfileDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateProfileDTO;
import com.sweetpotato.anywherewithyou.user.exception.UserNotFoundException;
import com.sweetpotato.anywherewithyou.user.service.ProfileService;

@WebMvcTest(controllers = ProfileController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtAuthFilter.class, SecurityConfig.class}))
@AutoConfigureMockMvc(addFilters = false)
class ProfileControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private ProfileService profileService;

    private Authentication authFor(String email) {
        Authentication auth = mock(Authentication.class);
        willReturn(email).given(auth).getName();
        return auth;
    }

    @Test
    @DisplayName("GET /users/profile returns 200 with ProfileDTO")
    void getProfileReturns200() {
        given(profileService.getProfile("admin@awy.local"))
                .willReturn(new ProfileDTO("admin", "admin@awy.local"));

        var result = mvc.get()
                .uri("/users/profile")
                .principal(authFor("admin@awy.local"))
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("admin");
        assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("admin@awy.local");
    }

    @Test
    @DisplayName("GET /users/profile returns 401 when user no longer exists")
    void getProfileReturns401WhenUserMissing() {
        given(profileService.getProfile("missing@awy.local"))
                .willThrow(new UserNotFoundException("missing@awy.local"));

        var result = mvc.get()
                .uri("/users/profile")
                .principal(authFor("missing@awy.local"))
                .exchange();

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("PATCH /users/profile updates username and returns 200")
    void updateProfileReturns200() {
        given(profileService.updateProfile("admin@awy.local", new UpdateProfileDTO("new_admin")))
                .willReturn(new ProfileDTO("new_admin", "admin@awy.local"));

        var result = mvc.patch()
                .uri("/users/profile")
                .principal(authFor("admin@awy.local"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"new_admin\"}")
                .exchange();

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("new_admin");
        then(profileService).should()
                .updateProfile("admin@awy.local", new UpdateProfileDTO("new_admin"));
    }

    @Test
    @DisplayName("PATCH /users/profile returns 400 when username is blank")
    void updateProfileRejectsBlankUsername() {
        var result = mvc.patch()
                .uri("/users/profile")
                .principal(authFor("admin@awy.local"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"   \"}")
                .exchange();

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        then(profileService).shouldHaveNoInteractions();
    }
}
