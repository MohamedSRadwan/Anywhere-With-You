package com.AnywhereWithYou.Backend.Controller;

import com.AnywhereWithYou.Backend.DTO.AuthResponseDTO;
import java.security.GeneralSecurityException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AnywhereWithYou.Backend.DTO.GoogleAuthDTO;
import com.AnywhereWithYou.Backend.DTO.LoginDTO;
import com.AnywhereWithYou.Backend.Entity.RoleEnum;
import com.AnywhereWithYou.Backend.Entity.UserDetails;
import com.AnywhereWithYou.Backend.Service.JwtService;
import com.AnywhereWithYou.Backend.Service.UserDetailsService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;

import java.util.Map;

@CrossOrigin(
        originPatterns = {
                "http://localhost:[*]",
                "http://127.0.0.1:[*]"
        }
) // Allow requests from flutter on any port
@RestController
@RequestMapping("/auth")
public class LoginController {

    private final AuthenticationManager authManager;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    
    @Value("${google.client-id}")
    private String googleClientId;

    @Autowired
    public LoginController(
            AuthenticationManager authManager,
            PasswordEncoder passwordEncoder,
            UserDetailsService userDetailsService,
            JwtService jwtService) {
        this.authManager = authManager;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody LoginDTO loginDTO) {
        System.out.println("Sign in request received: " + loginDTO);
        UserDetails user = userDetailsService.getUserDetailsByEmail(loginDTO.getEmail());
        if (user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getHashedPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }
        String token = jwtService.generateToken(user);
        System.out.println("token:" + token);
        return ResponseEntity.ok(toResponse(user));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody LoginDTO loginDTO) {
        System.out.println("Sign up request received: " + loginDTO);
        if (userDetailsService.doesUserExist(loginDTO.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "User already exists"));
        }
        UserDetails user = userDetailsService.createUser(
                loginDTO.getEmail(),
                loginDTO.getUsername(),
                passwordEncoder.encode(loginDTO.getPassword()),
                RoleEnum.USER);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(user));
    }

    private AuthResponseDTO toResponse(UserDetails user) {
        return new AuthResponseDTO(
                jwtService.generateToken(user),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name());
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleSignIn(@RequestBody GoogleAuthDTO request)
        throws GeneralSecurityException, IOException {
        if (request == null || request.getIdToken() == null || request.getIdToken().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Google ID token is required"));
        }

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
            new NetHttpTransport(),
            JacksonFactory.getDefaultInstance())
            .setAudience(List.of(googleClientId))
            .build();

        GoogleIdToken verifiedToken = verifier.verify(request.getIdToken());

        if (verifiedToken == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid Google token"));
        }

        GoogleIdToken.Payload payload = verifiedToken.getPayload();
        String email = payload.getEmail();
        String username = (String) payload.get("name");

        UserDetails user = userDetailsService.getUserDetailsByEmail(email);

        if (user == null) {
            user = userDetailsService.createUser(
                email,
                username != null ? username : email,
                passwordEncoder.encode(UUID.randomUUID().toString()),
                RoleEnum.USER);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(user));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(user));
    }

    private AuthResponseDTO toResponse(UserDetails user) {
        return new AuthResponseDTO(
                jwtService.generateToken(user),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name());
    }
}