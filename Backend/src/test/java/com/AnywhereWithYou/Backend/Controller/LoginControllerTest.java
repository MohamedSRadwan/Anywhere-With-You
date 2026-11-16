package com.AnywhereWithYou.Backend.Controller;

import com.AnywhereWithYou.Backend.DTO.LoginDTO;
import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import com.AnywhereWithYou.Backend.Service.JwtService;
import com.AnywhereWithYou.Backend.Service.UserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    private LoginController controller() {
        return new LoginController(
                authenticationManager,
                passwordEncoder,
                userDetailsService,
                jwtService);
    }

    @Test
    void signInReturnsUnauthorizedForUnknownUser() {
        LoginDTO login = new LoginDTO("missing@example.com", "password", "missing");
        when(userDetailsService.getUserDetailsByEmail(login.getEmail())).thenReturn(null);

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", "Invalid credentials"), response.getBody());
    }

    @Test
    void signInReturnsUnauthorizedForIncorrectPassword() {
        LoginDTO login = new LoginDTO("user@example.com", "wrong", "user");
        UserDetails user = new UserDetails(
                login.getEmail(), "user", "hashed-password", RoleEnum.USER);
        when(userDetailsService.getUserDetailsByEmail(login.getEmail())).thenReturn(user);
        when(passwordEncoder.matches(login.getPassword(), user.getHashedPassword())).thenReturn(false);

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(passwordEncoder).matches(login.getPassword(), user.getHashedPassword());
    }

    @Test
    void signInReturnsTokenForValidCredentials() {
        LoginDTO login = new LoginDTO("user@example.com", "password", "user");
        UserDetails user = new UserDetails(
                login.getEmail(), "user", "hashed-password", RoleEnum.USER);
        when(userDetailsService.getUserDetailsByEmail(login.getEmail())).thenReturn(user);
        when(passwordEncoder.matches(login.getPassword(), user.getHashedPassword())).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        ResponseEntity<?> response = controller().signIn(login);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("token", "jwt-token"), response.getBody());
    }

    @Test
    void signUpReturnsConflictWhenEmailAlreadyExists() {
        LoginDTO login = new LoginDTO("existing@example.com", "password", "existing");
        when(userDetailsService.doesUserExist(login.getEmail())).thenReturn(true);

        ResponseEntity<?> response = controller().signUp(login);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(Map.of("error", "User already exists"), response.getBody());
    }

    @Test
    void signUpEncodesPasswordCreatesUserAndReturnsToken() {
        LoginDTO login = new LoginDTO("new@example.com", "password", "new_user");
        UserDetails user = new UserDetails(
                login.getEmail(), login.getUsername(), "hashed-password", RoleEnum.USER);
        when(userDetailsService.doesUserExist(login.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(login.getPassword())).thenReturn("hashed-password");
        when(userDetailsService.createUser(
                login.getEmail(), login.getUsername(), "hashed-password", RoleEnum.USER)).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        ResponseEntity<?> response = controller().signUp(login);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(Map.of("token", "jwt-token"), response.getBody());
        verify(passwordEncoder).encode(login.getPassword());
        verify(userDetailsService).createUser(
                eq(login.getEmail()), eq(login.getUsername()), eq("hashed-password"),eq(RoleEnum.USER));
        assertInstanceOf(Map.class, response.getBody());
    }
}
