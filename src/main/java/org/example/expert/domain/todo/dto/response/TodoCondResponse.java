package org.example.expert.domain.todo.dto.response;

public record TodoCondResponse(
	Long id,
	String title,
	Long managerCount,
	Long commentCount
) {
}