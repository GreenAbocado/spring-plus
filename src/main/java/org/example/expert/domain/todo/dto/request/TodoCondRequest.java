package org.example.expert.domain.todo.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class TodoCondRequest {
	private final String title;
	private final LocalDateTime from;
	private final LocalDateTime to;
	private final String nickname;

	public TodoCondRequest(String title, LocalDate from, LocalDate to, String nickname) {
		this.title = (title == null || title.isBlank()) ? null : title.trim();
		this.from = from != null ? from.atStartOfDay() : null;
		this.to = to != null ? to.plusDays(1L).atStartOfDay() : null;
		this.nickname = (nickname == null || nickname.isBlank()) ? null : nickname.trim();
	}
}