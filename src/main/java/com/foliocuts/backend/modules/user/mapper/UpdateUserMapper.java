package com.foliocuts.backend.modules.user.mapper;

import com.foliocuts.backend.modules.auth.entities.User;
import com.foliocuts.backend.modules.user.dto.request.UpdateUserDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UpdateUserMapper {

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	@Mapping(target = "password", ignore = true)
	@Mapping(target = "email", ignore = true) // Email should not be updated through this DTO
	@Mapping(target = "status", ignore = true) // Status should not be updated through this DTO
	@Mapping(target = "role", ignore = true) // Role should not be updated through this DTO
	@Mapping(target = "createdAt", ignore = true) // Ignore createdAt
	@Mapping(target = "createdBy", ignore = true) // Ignore createdBy
	@Mapping(target = "updatedAt", ignore = true) // Ignore updatedAt
	@Mapping(target = "updatedBy", ignore = true) // Ignore updatedBy
	@Mapping(target = "id", ignore = true) // Ignore id
	@Mapping(target = "authorities", ignore = true)
	void UpdateUserDtoToUser(UpdateUserDto userUpdateDto, @MappingTarget User user);

}
