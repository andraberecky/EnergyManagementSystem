package org.example.authservice.service;

import org.example.authservice.messaging.UserSyncProducer;
import org.example.authservice.model.AuthModel;
import org.example.authservice.repository.AuthRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSyncProducer userSyncProducer;

    public AuthService(
            AuthRepository authRepository,
            PasswordEncoder passwordEncoder,
            UserSyncProducer userSyncProducer) {

        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSyncProducer = userSyncProducer;
    }

    public AuthModel register(
            String username,
            String password,
            String name,
            String email,
            String city,
            String role) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || name == null || name.isBlank()
                || email == null || email.isBlank()
                || city == null || city.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All registration fields are required");
        }

        if (!"ADMIN".equals(role) && !"CLIENT".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid role");
        }

        if (authRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        AuthModel auth = new AuthModel(
                username,
                passwordEncoder.encode(password),
                role
        );

        AuthModel saved = authRepository.save(auth);

        try {
            userSyncProducer.publishUserCreated(
                    username,
                    name,
                    email,
                    city,
                    role
            );

            return saved;

        } catch (Exception e) {
            authRepository.delete(saved);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not publish user registration event",
                    e
            );
        }
    }

    public AuthModel authenticate(String username, String password) {

        AuthModel auth = authRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid username or password"));

        if (!passwordEncoder.matches(password, auth.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Invalid username or password");
        }

        return auth;
    }

    public void deleteByUsername(String username) {

        AuthModel auth = authRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authentication account not found"));

        authRepository.delete(auth);
    }

    public void updateRole(String username, String role) {

        if (role == null
                || (!role.equals("ADMIN") && !role.equals("CLIENT"))) {

            throw new IllegalArgumentException("Invalid user role");
        }

        AuthModel auth = authRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authentication account not found"));

        auth.setRole(role);
        authRepository.save(auth);
    }
}
