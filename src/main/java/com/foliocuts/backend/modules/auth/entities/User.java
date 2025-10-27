package com.foliocuts.backend.modules.auth.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.foliocuts.backend.common.entities.BaseEntity;
import com.foliocuts.backend.enums.ERole;
import com.foliocuts.backend.enums.EUserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;



@Getter
@Setter
@Entity
@Table(name = "users")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "password")
public class User extends BaseEntity implements UserDetails {

	@Column(nullable = false,unique = true)
	private String email;

	@Column(nullable = false)
	@JsonIgnore
	private String password;

	private String fullName;

	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private ERole role = ERole.USER;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private EUserStatus status = EUserStatus.PENDING;


	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return this.role.getListAuthorities();
	}

	@Override
	public String getPassword() {
		return this.password;
	}

	@Override
	public String getUsername() {
		return this.email;
	}
}
