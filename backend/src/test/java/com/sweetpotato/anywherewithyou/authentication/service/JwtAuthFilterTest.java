package com.sweetpotato.anywherewithyou.authentication.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.Claims;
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

    @Test
    void filterAlwaysContinuesTheRequest() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterRejectsNonUuidSubjectAndLeavesContextUnauthenticated() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService);
        when(request.getHeader("Authorization")).thenReturn("Bearer legacy-email-token");
        when(jwtService.validateToken("legacy-email-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn("user@example.com");
        when(claims.get("role", String.class)).thenReturn("USER");

        filter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void filterAuthenticatesValidUuidSubject() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService);
        String userId = UUID.randomUUID().toString();
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-uuid-token");
        when(jwtService.validateToken("valid-uuid-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(userId);
        when(claims.get("role", String.class)).thenReturn("ADMIN");

        filter.doFilter(request, response, filterChain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals(userId, auth.getName());
        verify(filterChain).doFilter(request, response);
    }
}
