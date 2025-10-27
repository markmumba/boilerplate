package com.foliocuts.backend.modules.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ActiveAccountRequestDto {

	@Email(message = "Email is not valid", regexp = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$" )
	@NotBlank(message = "Email is required")
	@NotEmpty(message = "Email cannot be empty")
	@Schema(description = "Email of the user",example = "john.doe@example.com")
	private String email;

	@NotBlank(message = "OTP is required")
	@NotEmpty(message = "OTP cannot be empty")
	@Schema(description = "OTP of the user",example = "123456")
	private String otp;

}
