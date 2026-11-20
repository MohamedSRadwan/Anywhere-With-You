package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.Entity.User;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    /*
    Inherits from OncePerRequestFilter. 
    Intercepts every request, 
    reads the Authorization: Bearer <token> header from the request, 
    extracts the token and calls JwtService for validation. 
    Upon successful validation, it sets the user authentication information into SecurityContextHolder. 
    If there is no token or validation fails, it does nothing and lets the request continue through the filter chain 
    (whether it can ultimately be accessed is determined by SecurityConfig).
    */
    private final JwtService jwtService;

    private final UserDetailsService userDetailsService ;

    public JwtAuthFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization") ;

        if(header!= null && header.startsWith("Bearer ")){
            String token = header.substring(7) ;
            try{
                String email = jwtService.extractEmail(token);
                User user = userDetailsService.getUserDetailsByEmail(email) ;
                if (user != null)
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                            )
                    );
            } catch (JwtException | IllegalArgumentException _) {}
        }
        filterChain.doFilter(request, response);
    }
}