package com.foliocuts.backend.filter;

import com.foliocuts.backend.constants.WhiteListUrlConstant;
import com.foliocuts.backend.shared.JwtServiceInterface;
import com.foliocuts.backend.utils.JwtFunctionUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final AntPathMatcher pathMatcher ;
	private final JwtFunctionUtil jwtFunctionUtil;
	private final JwtServiceInterface jwtService;

	@Override
	protected void doFilterInternal(@NonNull  HttpServletRequest request,
									@NonNull HttpServletResponse response,
									@NonNull FilterChain filterChain) throws ServletException, IOException {
		if (isPublicRoute((request))){
			filterChain.doFilter(request, response);
			return;
		}
		String jwt = jwtFunctionUtil.extractTokenFromHeader(request);
		if(jwt !=null) {
			String username = jwtService.extractUsername(jwt);
			if(username != null && jwtFunctionUtil.isAuthenticationNotSet()){
				jwtFunctionUtil.authenticateUser(jwt,username,request);
			}
		}
		filterChain.doFilter(request, response);
	}

	private boolean isPublicRoute(HttpServletRequest request) {
		String method = request.getMethod();
		String path = request.getRequestURI();

		for (String pattern : WhiteListUrlConstant.PUBLIC_URLS) {
			if (pathMatcher.match(pattern, path)){
				return true;
			}
		}
		if ("GET".equalsIgnoreCase(method)) {
			for (String pattern: WhiteListUrlConstant.PUBLIC_GET_URLS){
				if (pathMatcher.match(pattern, path)){
					return true;
				}
			}
		}
		return false;
	}
}
