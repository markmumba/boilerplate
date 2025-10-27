package com.foliocuts.backend.modules.user.controller;

import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.modules.user.dto.request.UpdateUserDto;
import com.foliocuts.backend.modules.user.services.UserServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User", description = "User API")
@RequiredArgsConstructor
@Slf4j
public class UserController {
	private final UserServiceInterface userService;

	@Operation(summary = "Get user profile", description = "Get user profile")
	@GetMapping("/me")
	public ResponseEntity<?> getUserProfile(){
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		var user = (User) auth.getPrincipal();
		UUID userId = user.getId();
		log.info("Fetching user profile for userId: {}",userId);
		return userService.getUserProfile(userId);
	}

	@Operation(summary = "Update user profile", description = "Update user profile")
	@PutMapping("/me/update")
	public ResponseEntity<?> updateUserProfile(@Valid @RequestBody UpdateUserDto updateUserDto){
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		var user = (User) auth.getPrincipal();
		UUID userId = user.getId();

		log.info("Updating user profile for userId: {}",userId);
		return userService.updateUserProfile(userId,updateUserDto);
	}




}
