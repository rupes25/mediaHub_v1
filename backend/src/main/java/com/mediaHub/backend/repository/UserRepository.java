package com.mediaHub.backend.repository;

import com.mediaHub.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCase(String emailOrUsername);

    Optional<User> findByUsernameIgnoreCase(String emailOrUsername);
}
