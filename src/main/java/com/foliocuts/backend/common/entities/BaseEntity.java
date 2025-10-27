package com.foliocuts.backend.common.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Getter
@Setter
@MappedSuperclass
public class BaseEntity extends BaseAuditingEntity{

	@Id
	@UuidGenerator
	@Column(name = "id",updatable = false,nullable = false)
	private UUID id;
}
