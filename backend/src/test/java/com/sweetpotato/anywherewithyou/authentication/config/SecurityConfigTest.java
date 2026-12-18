package com.sweetpotato.anywherewithyou.authentication.config;

import com.sweetpotato.anywherewithyou.authentication.service.AccessTokenService;
import com.sweetpotato.anywherewithyou.authentication.service.JwtAuthFilter;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = SecurityConfigTest.RoleProtectedController.class,
        properties = "awy.cors.allowed-origin-patterns=*",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthFilter.class))
@Import({
        SecurityConfig.class,
        SecurityConfigTest.JwtFilterTestConfiguration.class,
        SecurityConfigTest.RoleProtectedController.class
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void allowsAdminRole() throws Exception {
        mockMvc.perform(get("/test/admin")
                        .with(SecurityMockMvcRequestPostProcessors
                                .user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string("admin"));
    }

    @Test
    void rejectsAuthenticatedUserWithoutAdminRole() throws Exception {
        mockMvc.perform(get("/test/admin")
                        .with(SecurityMockMvcRequestPostProcessors
                                .user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/test/admin"))
                .andExpect(status().isUnauthorized());
    }

    @RestController
    public static class RoleProtectedController {
        @GetMapping("/test/admin")
        @PreAuthorize("hasRole('ADMIN')")
        public String adminOnly() {
            return "admin";
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class JwtFilterTestConfiguration {
        @Bean
        JwtAuthFilter jwtAuthFilter() {
            return new JwtAuthFilter(mock(AccessTokenService.class),
                    mock(UserRepository.class));
        }
    }
}
