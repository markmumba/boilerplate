package com.foliocuts.backend.modules.user.services;

import com.foliocuts.backend.modules.user.dto.request.UpdateUserDto;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface UserServiceInterface {
	ResponseEntity<?>  getUserProfile(UUID userId);
	ResponseEntity<?>  updateUserProfile(UUID userId ,UpdateUserDto updateUserDto);
}
