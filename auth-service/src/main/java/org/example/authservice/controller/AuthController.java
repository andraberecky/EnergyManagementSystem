package org.example.authservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

import org.example.authservice.dto.AuthResponse;
import org.example.authservice.dto.LoginRequest;
import org.example.authservice.dto.RegisterRequest;
import org.example.authservice.dto.RegisterResponse;
import org.example.authservice.model.AuthModel;
import org.example.authservice.service.AuthService;
import org.example.authservice.service.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(
        name = "Authentication",
        description = "Operations for user registration, login and account management"
)
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Operation(
            summary = "Register a new user",
            description = "Creates user credentials and registers a new account in the system."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registration successful"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data or username already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody(description = "Registration information", required = true)
            @org.springframework.web.bind.annotation.RequestBody RegisterRequest request) {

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

    @Operation(
            summary = "Login",
            description = "Authenticates a user and generates a JWT token for accessing protected endpoints."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful. Returns JWT token and user information"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody(description = "Login credentials", required = true)
            @org.springframework.web.bind.annotation.RequestBody LoginRequest request) {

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

    @Operation(
            summary = "Delete user credentials",
            description = "Deletes the authentication credentials associated with a username."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User credentials deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User credentials not found")
    })
    @DeleteMapping("/internal/users/{username}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "Username of the user to delete", example = "client1")
            @PathVariable String username) {

        authService.deleteByUsername(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update user role",
            description = "Updates the role associated with a user's authentication credentials."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User role updated successfully"),
            @ApiResponse(responseCode = "404", description = "User credentials not found")
    })
    @PutMapping("/internal/users/{username}/role")
    public ResponseEntity<Void> updateUserRole(
            @Parameter(description = "Username of the user", example = "client1")
            @PathVariable String username,
            @Parameter(description = "New role assigned to the user", example = "ADMIN")
            @RequestParam String role) {

        authService.updateRole(username, role);
        return ResponseEntity.noContent().build();
    }
}
