package com.foliocuts.backend.modules.auth.mapper;

import com.foliocuts.backend.modules.auth.dto.response.LoginResponseDto;
import com.foliocuts.backend.modules.auth.dto.response.RegisterResponseDto;
import com.foliocuts.backend.modules.auth.dto.response.TokenResponseDto;
import com.foliocuts.backend.modules.auth.dto.response.UserResponseDto;
import com.foliocuts.backend.modules.auth.entities.RefreshToken;
import com.foliocuts.backend.modules.auth.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.time.Instant;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthMapper  {
	UserResponseDto usertoUserResponseDto(User user);

	RegisterResponseDto userToRegisterResponseDto(User user);

	@Mapping(target = "userResponseDto",source = "user")
	LoginResponseDto userToLoginResponseDto(User user,String accessToken,String refreshToken);

	TokenResponseDto newTokenToTokenResponseDto(String accessToken,String refreshToken);

	@Mapping(target = "isRevoked", constant = "false")
	RefreshToken userToRefreshToken(User user, String token, Instant expiryDate);

}
