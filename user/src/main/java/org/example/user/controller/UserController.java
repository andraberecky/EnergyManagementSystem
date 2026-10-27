package org.example.user.controller;

import org.example.user.model.UserModel;
import org.example.user.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.example.user.dto.CreateProfileRequest;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserModel> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{username}")
    public UserModel getUserByUsername(
            @PathVariable String username) {
        return userService.getUserByUsername(username);
    }

    @PostMapping
    public UserModel createUser(@RequestBody UserModel user) {
        return userService.createUser(user);
    }

    @PutMapping("/{username}")
    public UserModel updateUser(
            @PathVariable String username,
            @RequestBody UserModel user) {
        return userService.updateUser(username, user);
    }

    @DeleteMapping("/{username}")
    public void deleteUser(@PathVariable String username) {
        userService.deleteUser(username);
    }

    @PostMapping("/internal/register")
    public UserModel registerProfile(
            @RequestBody CreateProfileRequest request) {

        return userService.createProfile(
                request.getUsername(),
                request.getName(),
                request.getEmail(),
                request.getCity(),
                request.getRole()
        );
    }
}