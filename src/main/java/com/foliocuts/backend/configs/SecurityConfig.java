package com.foliocuts.backend.configs;

import com.foliocuts.backend.constants.WhiteListUrlConstant;
import com.foliocuts.backend.exceptions.CustomAuthenticationEntryPoint;
import com.foliocuts.backend.filter.JwtAuthenticationFilter;
import com.foliocuts.backend.handlers.CustomAccessDeniedHandler;
import com.foliocuts.backend.handlers.OAuth2AuthenticationFailureHandler;
import com.foliocuts.backend.handlers.OAuth2AuthenticationSuccessHandler;
import com.foliocuts.backend.shared.services.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final AuthenticationProvider authenticationProvider;
	private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
	private final CustomAccessDeniedHandler customAccessDeniedHandler;
	private final CustomOAuth2UserService customOAuth2UserService;
	private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
	private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
	private final CorsConfigurationSource corsConfigurationSource;


	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.cors(cors -> cors.configurationSource(corsConfigurationSource))
				.csrf(CsrfConfigurer::disable)
				.exceptionHandling(this::exceptionHandling)
				.sessionManagement(this::sessionManagement)
				.authorizeHttpRequests(this::authorizeHttpRequests)
				.authenticationProvider(authenticationProvider)
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
				.oauth2Login(this::oauth2Login)
				.build();
	}

	private void authorizeHttpRequests(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth
	){
		auth
				.requestMatchers(WhiteListUrlConstant.PUBLIC_URLS).permitAll()
				.requestMatchers(HttpMethod.GET, WhiteListUrlConstant.PUBLIC_GET_URLS).permitAll()
				.anyRequest().authenticated();
	}

	private void sessionManagement(
			SessionManagementConfigurer<HttpSecurity>  session
	){
		session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
	}

	private void exceptionHandling(
			ExceptionHandlingConfigurer<HttpSecurity>  exception
	){
		exception.accessDeniedHandler(customAccessDeniedHandler)
				.authenticationEntryPoint(customAuthenticationEntryPoint);
	}
	private void oauth2Login(OAuth2LoginConfigurer<HttpSecurity> oauth2){
		oauth2
				.authorizationEndpoint(authorization -> authorization.baseUri(WhiteListUrlConstant.OAUTH2_LOGIN_URL))
				.redirectionEndpoint(redirection -> redirection.baseUri(WhiteListUrlConstant.OAUTH2_REDIRECT_URL))
				.userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
				.successHandler(oAuth2AuthenticationSuccessHandler)
				.failureHandler(oAuth2AuthenticationFailureHandler);
	}
}
