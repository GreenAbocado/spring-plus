package org.example.expert.domain.todo.dto.response;

public record TodoCondResponse(
	String title,
	Long managerCount,
	Long commentCount
) {
}