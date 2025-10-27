package com.foliocuts.backend.modules.auth.repositories;

import com.foliocuts.backend.modules.auth.entities.RefreshToken;
import com.foliocuts.backend.modules.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

	List<RefreshToken> findAllByUserAndIsRevokedFalse(User user);

	Optional<RefreshToken> findByToken(String token);
}
