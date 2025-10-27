package com.foliocuts.backend.modules.user.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.FieldDefaults;


@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
@Schema(description = "Data transfer object for updating user profile ")
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateUserDto {
	@Schema(description = "Full name of the user",example = "john doe")
	String fullName;
	@Schema(description = "Phone number of the user",example = "+91 9876543210")
	String phone;
	@Schema(description = "Address of the user",example = "123, ABC Street, New York")
	String address;
	@Schema(description = "Date of birth of the user",example = "1990-01-01")
	String dateOfBirth;
	@Schema(description = "Description of the user")
	String description;
}

