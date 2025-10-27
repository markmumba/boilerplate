package com.foliocuts.backend.modules.auth.entities;

import com.foliocuts.backend.common.entities.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken  extends BaseEntity {
	@Column(length = 512)
	private String token;

	@Column()
	@Builder.Default
	private boolean isRevoked = false;

	@Column()
	private Instant expiryDate;

	@ManyToOne
	@JoinColumn(name="user_id")
	private User user;
}
