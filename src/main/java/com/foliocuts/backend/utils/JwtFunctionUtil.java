package com.foliocuts.backend.utils;

import com.foliocuts.backend.shared.JwtServiceInterface;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class JwtFunctionUtil {
	private final JwtServiceInterface jwtService;
	private final UserDetailsService userDetailsService;

	public String extractTokenFromHeader(HttpServletRequest request) {
		 final String authHeader =  request.getHeader(HttpHeaders.AUTHORIZATION);
		 if(authHeader != null && authHeader.startsWith("Bearer ")){
			 return authHeader.substring(7);
		 }
		 return null;
	}

	public boolean isAuthenticationNotSet() {
		return SecurityContextHolder.getContext().getAuthentication() == null;
	}

	public void authenticateUser(String jwt, String username, HttpServletRequest request) {
		UserDetails userDetails = userDetailsService.loadUserByUsername(username);

		if(jwtService.isTokenValid(jwt,userDetails)) {
			PreAuthenticatedAuthenticationToken authToken = new PreAuthenticatedAuthenticationToken(userDetails,null,userDetails.getAuthorities());

			authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authToken);
		}

	}
}
