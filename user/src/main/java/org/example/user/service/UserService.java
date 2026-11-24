package org.example.user.service;

import org.example.user.messaging.UserSyncProducer;
import org.example.user.model.UserModel;
import org.example.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserSyncProducer userSyncProducer;

    public UserService(
            UserRepository userRepository,
            UserSyncProducer userSyncProducer) {

        this.userRepository = userRepository;
        this.userSyncProducer = userSyncProducer;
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

        return userRepository.save(user);
    }

    public UserModel updateUser(String username, UserModel user) {
        UserModel existing = getUserByUsername(username);

        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        existing.setCity(user.getCity());

        UserModel saved = userRepository.save(existing);

        userSyncProducer.publishUserUpdated(
                saved.getUsername(),
                saved.getRole()
        );

        return saved;
    }

    public void deleteUser(String username) {
        getUserByUsername(username);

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

        return userRepository.save(user);
    }

    public UserModel createProfileFromEvent(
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

        return userRepository.save(user);
    }
}
