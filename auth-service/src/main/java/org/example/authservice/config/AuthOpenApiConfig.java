package org.example.authservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Authentication API",
                version = "1.0",
                description = "API for authentication, registration and JWT token generation"
        )
)
public class AuthOpenApiConfig {
}