package org.example.expert.domain.todo.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.example.expert.domain.todo.dto.request.TodoCondRequest;
import org.example.expert.domain.todo.dto.request.TodoSearchCondition;
import org.example.expert.domain.todo.dto.response.TodoCondResponse;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomTodoRepository {
	Optional<Todo> findByIdWithUser(Long todoId);
	Page<TodoCondResponse> findByCondition(Pageable pageable, TodoCondRequest todoCondition);
	Page<TodoResponse> findAllByOrderByModifiedAtDesc(Pageable pageable, TodoSearchCondition condition);
}