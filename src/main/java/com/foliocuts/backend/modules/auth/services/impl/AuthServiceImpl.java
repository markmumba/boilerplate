package com.foliocuts.backend.modules.auth.services.impl;

import com.foliocuts.backend.utils.JwtFunctionUtil;
import com.foliocuts.backend.utils.OtpFunctionUtil;
import com.foliocuts.backend.common.response.ResponseBuilder;
import com.foliocuts.backend.configs.properties.JwtProperties;
import com.foliocuts.backend.constants.ApplicationConstants;
import com.foliocuts.backend.enums.EUserStatus;
import com.foliocuts.backend.exceptions.BadRequestException;
import com.foliocuts.backend.exceptions.ConflictException;
import com.foliocuts.backend.exceptions.ResourceNotFoundException;
import com.foliocuts.backend.modules.auth.dto.request.ActiveAccountRequestDto;
import com.foliocuts.backend.modules.auth.dto.request.LoginRequestDto;
import com.foliocuts.backend.modules.auth.dto.request.RefreshTokenDto;
import com.foliocuts.backend.modules.auth.dto.request.RegisterRequestDto;
import com.foliocuts.backend.modules.auth.entities.RefreshToken;
import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.modules.auth.mapper.AuthMapper;
import com.foliocuts.backend.modules.auth.repositories.RefreshTokenRepository;
import com.foliocuts.backend.modules.auth.repositories.UserRepository;
import com.foliocuts.backend.modules.auth.services.AuthServiceInterface;
import com.foliocuts.backend.shared.MailServiceInterface;
import com.foliocuts.backend.shared.services.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthServiceInterface {

	private static final int TIME_OTP_EXPIRATION = 3 * 60 * 1000; // 3 minutes
	private final JwtService jwtService;
	private final JwtProperties jwtProperties;
	private final JwtFunctionUtil jwtFunctionUtil;

	@Value("${spring.profiles.active}")
	private String activeProfile;

	private final UserRepository userRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final AuthMapper authMapper;
	private final OtpFunctionUtil otpFunctionUtil;
	private final MailServiceInterface mailService;


	@Override
	public ResponseEntity<?> register(RegisterRequestDto dto) {
		try {
			String emailRegister = dto.getEmail();
			validateEmailUniqueness(emailRegister);

			boolean isDevMode = activeProfile.equals("dev");

			if (!isDevMode) {
				sendOtpEmailAsync(emailRegister);
			}
			User newUser = User.builder()
					.email(emailRegister)
					.password(dto.getPassword())
					.status(isDevMode ? EUserStatus.ACTIVE : EUserStatus.PENDING)
					.fullName(dto.getFullName())
					.build();

			newUser.setPassword(passwordEncoder.encode(dto.getPassword()));
			userRepository.save(newUser);
			var response = authMapper.userToRegisterResponseDto(newUser);

			return ResponseBuilder.created("User registered succesfully", response);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public ResponseEntity<?> resendOTP(String email) {
		User user = getUserByEmail(email);
		if (user.getStatus() != EUserStatus.PENDING) {
			throw new BadRequestException("User is not in pending status, Cannot resend OTP");
		}
		String otp = otpFunctionUtil.generateOtp();
		otpFunctionUtil.storeOtp(email, otp, TIME_OTP_EXPIRATION);
		try {
			mailService.sendOtpEmail(email, otp);
		} catch (Exception e) {
			log.error("Failed to send OTP email", e);
			throw new BadRequestException("Failed to send OTP email");
		}
		return ResponseBuilder.success("OTP resent successfully");
	}

	@Override
	public ResponseEntity<?> activateAccount(ActiveAccountRequestDto activeAccountRequestDto) {
		String email = activeAccountRequestDto.getEmail();
		String otp = activeAccountRequestDto.getOtp();
		User user = getUserByEmail(email);
		if (user.getStatus() != EUserStatus.PENDING) {
			throw new BadRequestException("User is not in pending state,account cannot be activated");
		}
		if (otpFunctionUtil.validateOtp(email, otp)) {
			throw new BadRequestException("Invalid or expired Otp");
		}
		user.setStatus(EUserStatus.ACTIVE);
		userRepository.save(user);
		otpFunctionUtil.removeOtp(email);
		return ResponseBuilder.success("Account activated successfully");
	}


	@Override
	public ResponseEntity<?> login(LoginRequestDto dto) {
		try {
			User user = authenticate(dto.getEmail(), dto.getPassword());
			String accessToken = jwtService.generateToken(user);
			String refreshToken = createAndStoreRefreshToken(user);
			var response = authMapper.userToLoginResponseDto(user,accessToken,refreshToken);
			return ResponseBuilder.success("Login Successful",response);
		}finally {
			log.info("done");
		}
	}

	@Override
	public ResponseEntity<?> logout(HttpServletRequest request) {
		String token = jwtFunctionUtil.extractTokenFromHeader(request);
		if (token == null ) {
			throw new BadRequestException("Authorization header is missing or invalid");
		}
		String email = jwtService.extractUsername(token);
		User user = getUserByEmail(email);

		revokeAllTokensForUser(user);
		SecurityContextHolder.clearContext();
		log.info("User {} logged out successfully",user.getEmail());
		return ResponseBuilder.success("User logged out successfully");
	}

	@Override
	public ResponseEntity<?> refreshToken(RefreshTokenDto dto) {
		RefreshToken oldToken = getRefreshToken(dto.getRefreshToken());
		if (oldToken.isRevoked() || oldToken.getExpiryDate().isBefore(Instant.now())) {
			throw new BadRequestException("Token is revoked or expired");
		}
		oldToken.setRevoked(true);
		refreshTokenRepository.save(oldToken);

		User user = oldToken.getUser();
		String accessToken = jwtService.generateToken(user);
		String newRefreshToken = createAndStoreRefreshToken(user);

		var response = authMapper.newTokenToTokenResponseDto(accessToken,newRefreshToken);
		return ResponseBuilder.success("Token refreshed successfully",response);

	}

	private void validateEmailUniqueness(String email) {
		if (userRepository.existsByEmailAndStatus(email, EUserStatus.ACTIVE)) {
			throw new ConflictException("User with the email already exists");
		}
	}

	@Async("emailExecutor")
	public void sendOtpEmailAsync(String email) {
		try {
			String otp = otpFunctionUtil.generateOtp();
			otpFunctionUtil.storeOtp(email, otp, ApplicationConstants.OTP_EXPIRATION_MINUTES);
			mailService.sendOtpEmail(email, otp);

		} catch (Exception e) {
			log.error("Failed to send OTP email to : {}", email, e);

		}
	}

	private User authenticate(String email, String password) {
		try {
			Authentication authentication = new UsernamePasswordAuthenticationToken(email, password);
			Authentication authenticated = authenticationManager.authenticate(authentication);
			return (User) authenticated.getPrincipal();
		} catch (BadCredentialsException ex) {
			throw new UsernameNotFoundException("Invalid email or password");
		}
	}

	private String createAndStoreRefreshToken(User user) {
		String refreshToken = jwtService.generateRefreshToken(user);
		RefreshToken tokenEntity = authMapper.userToRefreshToken(user,refreshToken,Instant.now().plusMillis(jwtProperties.getRefreshExpiration()));
		refreshTokenRepository.save(tokenEntity);
		return refreshToken;
	}

	private void revokeAllTokensForUser(User user) {
		List<RefreshToken> tokens = refreshTokenRepository.findAllByUserAndIsRevokedFalse(user);
		tokens.forEach(t -> t.setRevoked(true));
		refreshTokenRepository.saveAll(tokens);
	}

	public RefreshToken getRefreshToken(String token){
		return refreshTokenRepository.findByToken(token)
				.orElseThrow(()-> new BadRequestException("Invalid Refresh token"));
	}



	private User getUserByEmail(String email) {
		return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
	}
}
