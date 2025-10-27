package com.foliocuts.backend.modules.user.services.impl;

import com.foliocuts.backend.common.response.ResponseBuilder;
import com.foliocuts.backend.exceptions.ResourceNotFoundException;
import com.foliocuts.backend.modules.auth.mapper.AuthMapper;
import com.foliocuts.backend.modules.auth.repositories.UserRepository;
import com.foliocuts.backend.modules.user.dto.request.UpdateUserDto;
import com.foliocuts.backend.modules.user.mapper.UpdateUserMapper;
import com.foliocuts.backend.modules.user.services.UserServiceInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserServiceInterface {
	private final UserRepository userRepository;
	private final AuthMapper userMapper;
	private final UpdateUserMapper updateUserMapper;


	@Override
	public ResponseEntity<?> getUserProfile(UUID userId) {
		var user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userId));
		var response = userMapper.usertoUserResponseDto(user);
		log.info("User profile fetched successfully for userId: {}",userId);
		return ResponseBuilder.success("User profile fetched successfully",response);
	}

	@Override
	public ResponseEntity<?> updateUserProfile(UUID userId, UpdateUserDto updateUserDto) {
		var user = userRepository.findById(userId)
				.orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + userId));
		updateUserMapper.UpdateUserDtoToUser(updateUserDto,user);
		var updatedUser = userRepository.save(user);
		var response = userMapper.usertoUserResponseDto(updatedUser);
		log.info("User profile updated successfully for userId: {}",userId);
		return ResponseBuilder.success("User profile updated successfully",response);
	}
}
