package com.foliocuts.backend.modules.auth.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponseDto {
	UUID id;
	String email;
	String fullName;
	String phone;
	String status;
	String role;
	String createdAt;
	String updatedAt;
}
