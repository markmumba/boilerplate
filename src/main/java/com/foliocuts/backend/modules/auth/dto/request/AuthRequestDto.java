package com.foliocuts.backend.modules.auth.dto.request;

import com.foliocuts.backend.common.validation.annotation.StrongPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthRequestDto {

	@Email(message = "Email format is not valid")
	@Size(max = 255, message = "Email must be less than 255 characters")
	@NotBlank(message = "Email is required")
	@Schema(description = "Email of the user",example = "john.doe@example.com")
	private String email;

//	@StrongPassword
	@NotBlank(message = "Password is required")
	@Schema(description = "Password of the user",example = "irer9320349")
	private String password;
}
