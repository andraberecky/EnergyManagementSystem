package org.example.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.example.user.model.UserModel;
import org.example.user.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.example.user.dto.CreateProfileRequest;

import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "Operations for managing users")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get all users",
            description = "Returns the list of all registered users."
    )
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    @GetMapping
    public List<UserModel> getAllUsers() {
        return userService.getAllUsers();
    }

    @Operation(
            summary = "Get user by username",
            description = "Returns the details of a user identified by username."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{username}")
    public UserModel getUserByUsername(
            @Parameter(description = "Username of the user", example = "client1")
            @PathVariable String username) {
        return userService.getUserByUsername(username);
    }

    @Operation(
            summary = "Create a user",
            description = "Creates a new user profile."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user data")
    })
    @PostMapping
    public UserModel createUser(
            @RequestBody(description = "User information", required = true)
            @org.springframework.web.bind.annotation.RequestBody UserModel user) {
        return userService.createUser(user);
    }

    @Operation(
            summary = "Update a user",
            description = "Updates the information of an existing user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{username}")
    public UserModel updateUser(
            @Parameter(description = "Username of the user to update", example = "client1")
            @PathVariable String username,
            @RequestBody(description = "Updated user information", required = true)
            @org.springframework.web.bind.annotation.RequestBody UserModel user) {
        return userService.updateUser(username, user);
    }

    @Operation(
            summary = "Delete a user",
            description = "Deletes a user identified by username."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{username}")
    public void deleteUser(
            @Parameter(description = "Username of the user to delete", example = "client1")
            @PathVariable String username) {
        userService.deleteUser(username);
    }

    @Operation(
            summary = "Register user profile",
            description = "Creates a user profile internally after registration."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid profile data")
    })
    @PostMapping("/internal/register")
    public UserModel registerProfile(
            @RequestBody(description = "Profile information", required = true)
            @org.springframework.web.bind.annotation.RequestBody CreateProfileRequest request) {

        return userService.createProfile(
                request.getUsername(),
                request.getName(),
                request.getEmail(),
                request.getCity(),
                request.getRole()
        );
    }
}
