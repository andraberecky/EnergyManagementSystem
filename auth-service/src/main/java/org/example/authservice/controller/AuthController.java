package org.example.authservice.controller;

import org.example.authservice.dto.AuthResponse;
import org.example.authservice.dto.LoginRequest;
import org.example.authservice.dto.RegisterRequest;
import org.example.authservice.dto.RegisterResponse;
import org.example.authservice.model.AuthModel;
import org.example.authservice.service.AuthService;
import org.example.authservice.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }


    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        try {
            AuthModel credential = authService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getName(),
                    request.getEmail(),
                    request.getCity(),
                    request.getRole()
            );

            RegisterResponse response = new RegisterResponse(
                    credential.getId(),
                    credential.getUsername(),
                    credential.getRole(),
                    "Registration successful"
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            AuthModel credential = authService.authenticate(
                    request.getUsername(),
                    request.getPassword()
            );

            String token = jwtService.generateToken(
                    credential.getUsername(),
                    credential.getRole()
            );

            AuthResponse response = new AuthResponse(
                    token,
                    credential.getUsername(),
                    credential.getRole()
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
    @DeleteMapping("/internal/users/{username}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String username) {
        authService.deleteByUsername(username);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/internal/users/{username}/role")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable String username,
            @RequestParam String role) {

        authService.updateRole(username, role);
        return ResponseEntity.noContent().build();
    }

}

