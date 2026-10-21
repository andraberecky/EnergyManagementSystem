package org.example.authservice.service;

import org.example.authservice.model.AuthModel;
import org.example.authservice.repository.AuthRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthRepository authRepository,
            PasswordEncoder passwordEncoder) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthModel register(String username, String password, String role) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required");
        }

        if (authRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        String passwordHash = passwordEncoder.encode(password);

        AuthModel auth = new AuthModel(username, passwordHash, role);

        return authRepository.save(auth);
    }

    public AuthModel authenticate(String username, String password) {
        AuthModel auth = authRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(password, auth.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return auth;
    }
}
