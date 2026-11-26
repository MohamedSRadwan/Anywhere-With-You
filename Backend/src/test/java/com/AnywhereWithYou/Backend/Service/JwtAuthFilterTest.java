package com.AnywhereWithYou.Backend.Service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.AnywhereWithYou.Backend.authentication.service.AccessTokenService;
import com.AnywhereWithYou.Backend.authentication.service.JwtAuthFilter;

import static org.mockito.Mockito.verify;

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

    @Test
    void filterAlwaysContinuesTheRequest() throws Exception {
        JwtAuthFilter filter = new JwtAuthFilter(jwtService);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }
}
