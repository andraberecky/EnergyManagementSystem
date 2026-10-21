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
            @RequestHeader(value = "X-Forwarded-Method", required = false) String method,
            @RequestHeader(value = "X-Forwarded-Uri", required = false) String uri) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = authentication.getName();
        String role = authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");

        if (uri == null || uri.contains("/internal")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean allowed = switch (role) {
            case "ADMIN" -> true;
            case "CLIENT" -> "GET".equalsIgnoreCase(method)
                    && uri.startsWith("/devices/user/");
            default -> false;
        };

        if (!allowed) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok()
                .header("X-User-Name", username)
                .header("X-User-Role", role)
                .build();
    }

}