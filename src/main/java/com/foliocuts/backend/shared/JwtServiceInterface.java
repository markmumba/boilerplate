package com.foliocuts.backend.shared;

import com.foliocuts.backend.enums.ERole;
import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.modules.auth.entities.User;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;
import java.util.function.Function;

public interface JwtServiceInterface {
	public String extractUsername(String token);
	public UUID extractUserId(String token);
	public ERole extractRole(String token);
	public EUserStatus extractUserStatus(String token);
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver);
	public String generateToken(User user);
	public String generateRefreshToken(User user);
	public boolean isTokenValid(String token, UserDetails userDetails);

}
