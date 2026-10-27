package org.example.user.repository;

import org.example.user.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserModel, String> {
    boolean existsByEmail(String email);
}
