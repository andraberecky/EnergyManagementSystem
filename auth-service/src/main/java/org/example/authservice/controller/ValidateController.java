package org.example.authservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class ValidateController {

    @GetMapping("/validate")
    public ResponseEntity<Void> validate(
            Authentication authentication,
            @RequestHeader(value = "X-Forwarded-Method", required = false)
            String method,
            @RequestHeader(value = "X-Forwarded-Uri", required = false)
            String uri) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        if (uri == null || uri.contains("/internal")) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        String username = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CLIENT"));

        boolean allowed = false;

        if (uri.startsWith("/users")) {
            allowed = isAdmin;
        } else if (uri.startsWith("/devices")) {
            if (isAdmin) {
                allowed = true;
            } else if (isClient
                    && "GET".equalsIgnoreCase(method)
                    && uri.startsWith("/devices/user/")) {

                String requestedUsername =
                        uri.substring("/devices/user/".length());

                allowed = username.equals(requestedUsername);
            }
        }

        if (!allowed) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        return ResponseEntity.ok()
                .header("X-User-Name", username)
                .header("X-User-Role", isAdmin ? "ADMIN" : "CLIENT")
                .build();
    }

    @GetMapping("/ws/validate")
    public ResponseEntity<?> validateWebSocket(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"));

        if (!isAdmin && !isClient) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                java.util.Map.of(
                        "username", username,
                        "role", isAdmin ? "ADMIN" : "CLIENT"
                )
        );
    }
}
