package com.foliocuts.backend.modules.auth.repositories;

import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.modules.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
	boolean existsByEmailAndStatus(String email, EUserStatus status);
	Optional<User> findByEmail(String email);
}
