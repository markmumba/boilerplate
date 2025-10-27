package com.foliocuts.backend.modules.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {
	private String accessToken;
	private String refreshToken;

	@JsonProperty("user")
	private UserResponseDto userResponseDto;
}
