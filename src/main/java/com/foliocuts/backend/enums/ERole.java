package com.foliocuts.backend.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static com.foliocuts.backend.enums.EPermissions.*;

@RequiredArgsConstructor
public enum ERole {
	USER(Collections.emptySet()),
	OWNER(
			Set.of(ADMIN_READ,
					ADMIN_UPDATE,
					ADMIN_CREATE,
					ADMIN_DELETE,
					MANAGER_READ,
					MANAGER_UPDATE,
					MANAGER_CREATE,
					MANAGER_DELETE,
					EMPLOYEE_READ,
					EMPLOYEE_UPDATE,
					EMPLOYEE_CREATE,
					EMPLOYEE_DELETE
			)
	),
	RECEPTIONIST(
			Set.of(
					MANAGER_READ,
					MANAGER_UPDATE,
					MANAGER_CREATE,
					MANAGER_DELETE,
					EMPLOYEE_READ,
					EMPLOYEE_UPDATE,
					EMPLOYEE_CREATE,
					EMPLOYEE_DELETE
			)
	),
	BARBER(
			Set.of(
					EMPLOYEE_READ,
					EMPLOYEE_UPDATE,
					EMPLOYEE_CREATE,
					EMPLOYEE_DELETE
			)
	),
	SERVICE_GIRL(
			Set.of(
					EMPLOYEE_READ,
					EMPLOYEE_UPDATE,
					EMPLOYEE_CREATE,
					EMPLOYEE_DELETE
			)
	);

	@Getter
	private final Set<EPermissions> listPermission;

	public List<SimpleGrantedAuthority> getListAuthorities() {
		var authorities = this.getListPermission().stream()
				.map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
				.collect(Collectors.toList());

		Comparator<SimpleGrantedAuthority> comparator = Comparator.comparing(SimpleGrantedAuthority::getAuthority);
		authorities.sort(comparator);
		StringBuilder sb = new StringBuilder("ROLE_");

		authorities.add(new SimpleGrantedAuthority(sb.append(this.name()).toString()));
		return authorities;
	}
}
