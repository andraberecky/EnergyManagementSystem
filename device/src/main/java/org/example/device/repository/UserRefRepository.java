package org.example.device.repository;

import org.example.device.model.UserRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRefRepository
        extends JpaRepository<UserRef, String> {
}
