package com.AnywhereWithYou.Backend.Controller;

import com.AnywhereWithYou.Backend.DTO.LoginDTO;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(
    originPatterns =  {
        "http://localhost:[*]",
        "http://127.0.0.1:[*]"
    }
) // Allow requests from flutter on any port
@RestController
@RequestMapping("/auth")
public class LoginController {

    public LoginController() {
        // TODO: inject LoginService
    }

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody LoginDTO loginDTO) {
        System.out.println("Sign in request received: " + loginDTO);
        // TODO: call LoginService
        return null;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signUp(@RequestBody LoginDTO loginDTO) {
        System.out.println("Sign up request received: " + loginDTO);
        // TODO: call LoginService
        return null;
    }
}