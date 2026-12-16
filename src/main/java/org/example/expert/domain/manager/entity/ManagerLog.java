package org.example.expert.domain.manager.entity;

import org.example.expert.domain.common.entity.CreatedTimestamped;
import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "log")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Immutable
public class ManagerLog extends CreatedTimestamped {

	private static final int REASON_LENGTH = 500;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long userId;

	private Long targetUserId;

	private Long todoId;

	private boolean success;

	@Column(length = REASON_LENGTH)
	private String failReason;

	@Builder
	private ManagerLog(Long userId, Long targetUserId, Long todoId, boolean success, String failReason) {
		if (success && failReason != null) {
			throw new IllegalArgumentException();
		}

		this.userId = userId;
		this.targetUserId = targetUserId;
		this.todoId = todoId;
		this.success = success;
		this.failReason = (failReason != null && failReason.length() > REASON_LENGTH)
			? failReason.substring(0, REASON_LENGTH) : failReason;
	}
}