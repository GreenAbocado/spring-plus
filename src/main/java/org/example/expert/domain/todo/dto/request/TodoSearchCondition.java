package org.example.expert.domain.todo.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class TodoSearchCondition{

	private final String weather;
	private final LocalDateTime startDate;
	private final LocalDateTime endDate;

	public TodoSearchCondition(String weather, LocalDate startDate, LocalDate endDate) {
		this.weather = (weather == null || weather.isBlank()) ? null : weather.trim();
		this.startDate = (startDate == null) ? null : startDate.atStartOfDay();
		this.endDate = (endDate == null) ? null : endDate.plusDays(1).atStartOfDay();
	}
}