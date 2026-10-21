package org.example.user.service;

import org.example.user.model.UserModel;
import org.example.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestClient deviceClient;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       RestClient deviceClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.deviceClient = deviceClient;
    }

    public List<UserModel> getAllUsers() {
        return userRepository.findAll();
    }

    public UserModel getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public UserModel createUser(UserModel user) {
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserModel saved = userRepository.save(user);

        try {
            deviceClient.post()
                    .uri("/devices/internal/users/{id}", saved.getId())
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            e.printStackTrace();
            userRepository.deleteById(saved.getId());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Device service unavailable");
        }
        return saved;
    }

    public UserModel updateUser(Long id, UserModel user) {
        UserModel existing = getUserById(id);

        existing.setUsername(user.getUsername());
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        existing.setCity(user.getCity());

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(existing);
    }

    public void deleteUser(Long id) {
        getUserById(id);

        deviceClient.delete()
                .uri("/devices/internal/users/{id}", id)
                .retrieve()
                .toBodilessEntity();

        userRepository.deleteById(id);
    }
}