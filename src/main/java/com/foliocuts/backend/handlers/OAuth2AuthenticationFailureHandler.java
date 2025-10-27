package com.foliocuts.backend.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foliocuts.backend.common.response.ResponseBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationFailureHandler  implements AuthenticationFailureHandler {

	private final ObjectMapper objectMapper;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
		var res = ResponseBuilder.badRequest("Authentication failed: " + exception.getMessage());
		int status = res.getStatusCode().value();
		response.setStatus(status);
		response.setContentType("application/json");
		objectMapper.writeValue(response.getWriter(), res);
	}
}
