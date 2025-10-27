package com.foliocuts.backend.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foliocuts.backend.common.response.ResponseBuilder;
import com.foliocuts.backend.modules.auth.mapper.AuthMapper;
import com.foliocuts.backend.modules.auth.repositories.UserRepository;
import com.foliocuts.backend.shared.JwtServiceInterface;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler  implements AuthenticationSuccessHandler {

	private final UserRepository userRepository;
	private final JwtServiceInterface jwtService;
	private AuthMapper authMapper;
	private final ObjectMapper objectMapper;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request,
										HttpServletResponse response,
										Authentication authentication) throws IOException, ServletException {
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		if (oAuth2User == null) {
			response.setStatus(HttpStatus.UNAUTHORIZED.value());
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"Authentication failed: No user information available.\"}");
			return;
		}

		String email = oAuth2User.getAttribute("email");
		if (email == null || email.isBlank()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"OAuth2 provider did not provide an email.\"}");
			return;
		}

		var user = userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalStateException("User not found after OAuth2 authentication"));

		String accessToken = jwtService.generateToken(user);
		String refreshToken = jwtService.generateRefreshToken(user);

		var loginResponse = authMapper.userToLoginResponseDto(user,accessToken,refreshToken);

		response.setContentType("application/json");
		response.setStatus(HttpServletResponse.SC_OK);
		objectMapper.writeValue(response.getWriter(), ResponseBuilder.success("Login Successful",loginResponse));

		log.info("OAuth2 login success for user: {}",email);

	}
}
