package org.example.authservice.service;

import org.example.authservice.dto.CreateProfileRequest;
import org.example.authservice.model.AuthModel;
import org.example.authservice.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestClient userClient;
    private final RestClient deviceClient;

    public AuthService(
            AuthRepository authRepository,
            PasswordEncoder passwordEncoder,
            @Value("${USER_SERVICE_URL:http://user-service:8081}") String userServiceUrl,
            @Value("${DEVICE_SERVICE_URL:http://device-service:8082}") String deviceServiceUrl) {

        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;

        this.userClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();

        this.deviceClient = RestClient.builder()
                .baseUrl(deviceServiceUrl)
                .build();
    }

    public AuthModel register(String username, String password,
                              String name, String email, String city) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || name == null || name.isBlank()
                || email == null || email.isBlank()
                || city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "All registration fields are required");
        }

        if (authRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        AuthModel auth = new AuthModel(
                username,
                passwordEncoder.encode(password),
                "CLIENT"
        );

        AuthModel saved = authRepository.save(auth);

        try {
            CreateProfileRequest profile = new CreateProfileRequest(
                    username,
                    name,
                    email,
                    city,
                    "CLIENT"
            );

            userClient.post()
                    .uri("/users/internal/register")
                    .body(profile)
                    .retrieve()
                    .toBodilessEntity();

            deviceClient.post()
                    .uri("/devices/internal/users/{username}", username)
                    .retrieve()
                    .toBodilessEntity();

            return saved;

        } catch (Exception e) {
            e.printStackTrace();

            authRepository.delete(saved);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not complete registration. Please try again.",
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
}
