package com.foliocuts.backend.shared.services;

import com.foliocuts.backend.configs.properties.JwtProperties;
import com.foliocuts.backend.enums.ERole;
import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.shared.JwtServiceInterface;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.tokens.Token;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtService implements JwtServiceInterface {

	private final JwtProperties jwtProperties;

	@Override
	public String extractUsername(String token) {
			return extractClaim(token,Claims::getSubject);
	}

	@Override
	public UUID extractUserId(String token) {
		return extractClaim(token,claims -> claims.get("id",UUID.class));
	}

	@Override
	public ERole extractRole(String token) {
		return extractClaim(token,claims -> claims.get("role",ERole.class));
	}

	@Override
	public EUserStatus extractUserStatus(String token) {
		return extractClaim(token,claims -> claims.get("status",EUserStatus.class));
	}

	@Override
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims =  extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	@Override
	public String generateToken(User user) {
		Map<String ,Object >  extraClaims =getHashObject(user);
		return buildToken(extraClaims,user,jwtProperties.getRefreshExpiration());

	}

	private String buildToken(Map<String,Object> extraClaims,UserDetails userDetails,long expiration) {
		 return Jwts.builder()
				 .claims(extraClaims)
				 .subject(userDetails.getUsername())
				 .issuedAt(new Date(System.currentTimeMillis()))
				 .expiration(new Date(System.currentTimeMillis() + expiration))
				 .signWith(getSignInKey(), Jwts.SIG.HS256)
				 .compact();
	}

	@Override
	public String generateRefreshToken(User user) {
		Map<String,Object> extraClaims = getHashObject(user);
		return buildToken(extraClaims,user, jwtProperties.getRefreshExpiration());
	}

	@Override
	public boolean isTokenValid(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
	}


	private Map<String,Object>  getHashObject(User user) {
		Map<String,Object> extraClaims =  new HashMap<>();
		extraClaims.put("id", user.getId());
		extraClaims.put("role", user.getRole());
		extraClaims.put("email", user.getEmail());
		extraClaims.put("status", user.getStatus());
		return extraClaims;
	}

	private boolean isTokenExpired(String token) {return extractExpiration(token).before(new Date());}
	private Date extractExpiration(String token) { return extractClaim(token, Claims::getExpiration);}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(getSignInKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	private SecretKey getSignInKey() {
		byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecretKey());
		return Keys.hmacShaKeyFor(keyBytes);
	}
}
