package com.foliocuts.backend.modules.auth.services;

import com.foliocuts.backend.modules.auth.dto.request.ActiveAccountRequestDto;
import com.foliocuts.backend.modules.auth.dto.request.LoginRequestDto;
import com.foliocuts.backend.modules.auth.dto.request.RefreshTokenDto;
import com.foliocuts.backend.modules.auth.dto.request.RegisterRequestDto;
import com.foliocuts.backend.modules.auth.entities.RefreshToken;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface AuthServiceInterface {
	ResponseEntity<?> register (RegisterRequestDto dto);
	ResponseEntity<?> resendOTP(String email);
	ResponseEntity<?> activateAccount(ActiveAccountRequestDto activeAccountRequestDto);
	ResponseEntity<?> login (LoginRequestDto dto);
	ResponseEntity<?> logout(HttpServletRequest request);
	ResponseEntity<?> refreshToken(RefreshTokenDto dto);

}
