package com.foliocuts.backend.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foliocuts.backend.common.response.ResponseBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomAuthenticationEntryPoint  implements AuthenticationEntryPoint {
	private final ObjectMapper objectMapper;
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
		var res = ResponseBuilder.unauthorized("Unauthorized access. Please login to continue...");
		int status = res.getStatusCode().value();
		response.setStatus(status);
		response.setContentType("application/json");
		response.getWriter().write(objectMapper.writeValueAsString(res));
	}
}
