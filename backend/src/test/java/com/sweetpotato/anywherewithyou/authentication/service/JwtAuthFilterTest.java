package com.sweetpotato.anywherewithyou.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.user.model.AuthenticationProvider;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {
    @Mock
    private AccessTokenService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private Claims claims;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private JwtAuthFilter filter() {
        return new JwtAuthFilter(jwtService, userRepository);
    }

    private static User user(UUID id, UserStatus status) {
        return new User(id, "user@example.com", "test_user", "hashed-password",
                AuthenticationProvider.LOCAL, UserRole.USER, status, null, null);
    }

    @Test
    void filterAlwaysContinuesTheRequest() throws Exception {
        filter().doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterRejectsNonUuidSubjectAndLeavesContextUnauthenticated() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer legacy-email-token");
        when(jwtService.validateToken("legacy-email-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("user@example.com");
        when(claims.get("role", String.class)).thenReturn("USER");

        filter().doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterAuthenticatesValidUuidSubject() throws Exception {
        UUID userId = UUID.randomUUID();
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-uuid-token");
        when(jwtService.validateToken("valid-uuid-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("role", String.class)).thenReturn("ADMIN");
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user(userId, UserStatus.ACTIVATED)));

        filter().doFilter(request, response, filterChain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(userId.toString(), auth.getName());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterRejectsDeactivatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-uuid-token");
        when(jwtService.validateToken("valid-uuid-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("role", String.class)).thenReturn("USER");
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user(userId, UserStatus.DEACTIVATED)));

        filter().doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterRejectsUnknownUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-uuid-token");
        when(jwtService.validateToken("valid-uuid-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId.toString());
        when(claims.get("role", String.class)).thenReturn("USER");
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        filter().doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}
