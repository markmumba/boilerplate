package com.foliocuts.backend.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Objects;


@Component
@Slf4j
@RequiredArgsConstructor
public class OtpFunctionUtil {

	private static HashMap<String,String> redisService;

	public String generateOtp(int length) {
		StringBuilder otp = new StringBuilder();
		for (int i = 0; i < length; i++) {
			otp.append((int) (Math.random() * 10));
		}
		return otp.toString();
	}

	public String generateOtp() {
		return generateOtp(6); // Default OTP length is 6 digits
	}

	public void storeOtp(String key, String otp, long expirationTimeInSeconds) {
		Objects.requireNonNull(key, "Key must not be null");
		Objects.requireNonNull(otp, "OTP must not be null");
		if (expirationTimeInSeconds <= 0) {
			throw new IllegalArgumentException("Expiration time must be positive");
		}
	redisService.put(key, otp);
	}

	public String retrieveOtp(String key) {
		return (String) redisService.get(key);
	}

	public void deleteOtp(String key) {
		redisService.remove(key);
	}

	public boolean validateOtp(String key, String otp) {
		String storedOtp = retrieveOtp(key);
		return storedOtp != null && storedOtp.equals(otp) && validateOtp(otp);
	}


	public void removeOtp(String key) {
		deleteOtp(key);
	}

	private boolean validateOtp(String otp) {
		return otp.matches("\\d{6}");
	}
}

