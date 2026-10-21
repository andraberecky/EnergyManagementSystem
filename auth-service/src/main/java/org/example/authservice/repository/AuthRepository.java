package org.example.authservice.repository;

import org.example.authservice.model.AuthModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<AuthModel, Long> {
    Optional<AuthModel> findByUsername(String username);

    boolean existsByUsername(String username);
}
