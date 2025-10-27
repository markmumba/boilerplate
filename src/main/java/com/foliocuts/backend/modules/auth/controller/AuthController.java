package com.foliocuts.backend.modules.auth.controller;

import com.foliocuts.backend.modules.auth.dto.request.*;
import com.foliocuts.backend.modules.auth.services.AuthServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication API")
@RequiredArgsConstructor
public class AuthController {
	private final AuthServiceInterface authService;

	@Operation(summary = "Register a new user", description = "Register a new user with email and password")
	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDto registerRequestDto) {
		return authService.register(registerRequestDto);
	}

	@Operation(summary = "Resend OTP", description = "Resend OTP to the provided email")
	@PostMapping("/resend-otp")
	public ResponseEntity<?> resendOTP(@Valid @RequestBody ResendOtpRequestDto resendOtpRequestDto) {
		return authService.resendOTP(resendOtpRequestDto.getEmail());
	}
	@Operation(summary = "Activate account", description = "Activate account with OTP")
	@PostMapping("/activate")
	public ResponseEntity<?> activateAccount (@Valid @RequestBody ActiveAccountRequestDto activeAccountRequestDto){
		return authService.activateAccount(activeAccountRequestDto);
	}

 	@Operation(summary = "Login", description = "Login with email and password")
	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto dto) {
		return authService.login(dto);
	}

	@Operation(summary = "Refresh token", description = "Refresh token with refresh token")
	@PostMapping("/refresh-token")
	public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenDto dto) {
		return authService.refreshToken(dto);
	}

	@Operation(summary = "Logout", description = "Logout with refresh token")
	@DeleteMapping("/logout")
	public ResponseEntity<?> logout(HttpServletRequest request) {
		return authService.logout(request);
	}

}
