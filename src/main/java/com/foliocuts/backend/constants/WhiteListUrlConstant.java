package com.foliocuts.backend.constants;

public class WhiteListUrlConstant {
	public static final String OAUTH2_LOGIN_URL = "/api/v1/auth/oauth2/authorization";
	public static final String OAUTH2_REDIRECT_URL = "/api/v1/auth/oauth2/code/google";

	public static final String[] PUBLIC_URLS = {
			"/api/v1/auth/**"
	};

	public static final String[] PUBLIC_GET_URLS = {
			"/v3/api-docs/**",
			"/swagger-ui/**",
			"/swagger-ui.html",
			"/swagger-resources/**",
			"/webjars/**",
			"/configuration/**",
			"/actuator/**",
			"/oauth2/**"
	};
}