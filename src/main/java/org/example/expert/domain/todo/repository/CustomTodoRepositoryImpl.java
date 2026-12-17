package org.example.expert.domain.todo.repository;

import static org.example.expert.domain.comment.entity.QComment.*;
import static org.example.expert.domain.manager.entity.QManager.*;
import static org.example.expert.domain.todo.entity.QTodo.*;
import static org.example.expert.domain.user.entity.QUser.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.expert.domain.todo.dto.request.TodoCondRequest;
import org.example.expert.domain.todo.dto.request.TodoSearchCondition;
import org.example.expert.domain.todo.dto.response.TodoCondResponse;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.DateTimePath;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CustomTodoRepositoryImpl implements CustomTodoRepository{

	private final JPAQueryFactory queryFactory;

	@Override
	public Optional<Todo> findByIdWithUser(Long todoId) {
		return Optional.ofNullable(
			queryFactory
				.selectFrom(todo)
				.join(todo.user, user).fetchJoin()
				.where(todo.id.eq(todoId))
				.fetchOne()
		);
	}

	@Override
	public Page<TodoCondResponse> findByCondition(Pageable pageable, TodoCondRequest todoCondition) {
		List<TodoCondResponse> list = queryFactory
			.select(Projections.constructor(TodoCondResponse.class,
				todo.id,
				todo.title,
				JPAExpressions.select(manager.count()).from(manager).where(manager.todo.eq(todo)),
				JPAExpressions.select(comment.count()).from(comment).where(comment.todo.eq(todo))
				))
			.from(todo)
			.where(
				titleContains(todoCondition.getTitle()),
				dateInRange(todo.createdAt, todoCondition.getFrom(), todoCondition.getTo()),
				nicknameContains(todoCondition.getNickname())
			)
			.orderBy(todo.createdAt.desc())
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		JPAQuery<Long> countQuery = queryFactory
			.select(todo.count())
			.from(todo)
			.where(
				titleContains(todoCondition.getTitle()),
				dateInRange(todo.createdAt, todoCondition.getFrom(), todoCondition.getTo()),
				nicknameContains(todoCondition.getNickname())
			);

		return PageableExecutionUtils.getPage(list, pageable, countQuery::fetchOne);
	}

	@Override
	public Page<TodoResponse> findAllByOrderByModifiedAtDesc(Pageable pageable, TodoSearchCondition condition) {
		List<TodoResponse> list = queryFactory
			.select(Projections.constructor(TodoResponse.class,
				todo.id,
				todo.title,
				todo.contents,
				todo.weather,
				Projections.constructor(UserResponse.class, user.id, user.email),
				todo.createdAt,
				todo.modifiedAt
				))
			.from(todo)
			.join(todo.user, user)
			.where(weatherEq(condition.getWeather()), dateInRange(todo.modifiedAt, condition.getStartDate(), condition.getEndDate()))
			.orderBy(todo.modifiedAt.desc())
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		JPAQuery<Long> countQuery = queryFactory
			.select(todo.count())
			.from(todo)
			.where(weatherEq(condition.getWeather()), dateInRange(todo.modifiedAt, condition.getStartDate(), condition.getEndDate()));

		return PageableExecutionUtils.getPage(list, pageable, countQuery::fetchOne);
	}

	private BooleanExpression weatherEq(String weather) {
		return weather != null ? todo.weather.eq(weather) : null;
	}

	private BooleanExpression dateInRange(DateTimePath<LocalDateTime> path, LocalDateTime from, LocalDateTime to) {
		if (from == null && to == null) return null;
		if (from == null) return path.lt(to);
		if (to == null) return path.goe(from);
		return path.goe(from).and(path.lt(to));
	}

	private BooleanExpression titleContains(String title) {
		return title != null ? todo.title.contains(title) : null;
	}

	private BooleanExpression nicknameContains(String nickname) {
		if (nickname == null) return null;

		return JPAExpressions
			.selectOne()
			.from(manager)
			.join(manager.user, user)
			.where(
				manager.todo.eq(todo),
				user.nickname.contains(nickname)
				)
			.exists();
	}
}
