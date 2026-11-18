package org.example.user.service;

import org.example.user.messaging.UserSyncProducer;
import org.example.user.model.UserModel;
import org.example.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserSyncProducer userSyncProducer;
    private final RestClient authClient;

    public UserService(
            UserRepository userRepository,
            UserSyncProducer userSyncProducer) {

        this.userRepository = userRepository;
        this.userSyncProducer = userSyncProducer;

        this.authClient = RestClient.builder()
                .baseUrl("http://auth-service:8083")
                .build();
    }

    public List<UserModel> getAllUsers() {
        return userRepository.findAll();
    }

    public UserModel getUserByUsername(String username) {
        return userRepository.findById(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    public UserModel createUser(UserModel user) {
        if (userRepository.existsById(user.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        UserModel saved = userRepository.save(user);

        userSyncProducer.publishUserCreated(saved.getUsername());

        return saved;
    }

    public UserModel updateUser(String username, UserModel user) {
        UserModel existing = getUserByUsername(username);

        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        existing.setCity(user.getCity());

        return userRepository.save(existing);
    }

    public void deleteUser(String username) {
        getUserByUsername(username);

        try {
            authClient.delete()
                    .uri("/auth/internal/users/{username}", username)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not delete authentication account",
                    e);
        }

        userRepository.deleteById(username);

        userSyncProducer.publishUserDeleted(username);
    }

    public UserModel createProfile(
            String username,
            String name,
            String email,
            String city,
            String role) {

        if (username == null || username.isBlank()
                || name == null || name.isBlank()
                || email == null || email.isBlank()
                || city == null || city.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username, name, email and city are required");
        }

        if (userRepository.existsById(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        UserModel user = new UserModel(
                username,
                name,
                email,
                role == null || role.isBlank() ? "CLIENT" : role,
                city
        );

        UserModel saved = userRepository.save(user);

        userSyncProducer.publishUserCreated(saved.getUsername());

        return saved;
    }
}
