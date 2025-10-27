package com.foliocuts.backend.common.validation.validators;

import com.foliocuts.backend.common.validation.annotation.StrongPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

	@Override
	public boolean isValid(String password, ConstraintValidatorContext context) {
		if (password == null) {
			return false;
		}

		if (password.length() < 8) {
			return false;
		}

		// Must contain at least one uppercase letter
		if (!password.matches(".*[A-Z].*")) {
			return false;
		}

		// Must contain at least one lowercase letter
		if (!password.matches(".*[a-z].*")) {
			return false;
		}

		// Must contain at least one digit
		if (!password.matches(".*\\d.*")) {
			return false;
		}

		// Must contain at least one special character
		if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
			return false;
		}

		return true;
	}
}
