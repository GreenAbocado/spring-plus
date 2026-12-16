package org.example.expert.domain.todo.repository;

import static org.example.expert.domain.comment.entity.QComment.*;
import static org.example.expert.domain.manager.entity.QManager.*;
import static org.example.expert.domain.todo.entity.QTodo.*;
import static org.example.expert.domain.user.entity.QUser.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.expert.domain.todo.dto.request.TodoCondRequest;
import org.example.expert.domain.todo.dto.response.TodoCondResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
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
				todo.title,
				JPAExpressions.select(manager.count()).from(manager).where(manager.todo.eq(todo)),
				JPAExpressions.select(comment.count()).from(comment).where(comment.todo.eq(todo))
				))
			.from(todo)
			.where(searchConditions(todoCondition))
			.orderBy(todo.createdAt.desc())
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		JPAQuery<Long> countQuery = queryFactory
			.select(todo.count())
			.from(todo)
			.where(searchConditions(todoCondition));

		return PageableExecutionUtils.getPage(list, pageable, countQuery::fetchOne);
	}

	private BooleanExpression[] searchConditions(TodoCondRequest condition) {
		return new BooleanExpression[] {
			titleContains(condition.getTitle()),
			createdAtInRange(condition.getFrom(), condition.getTo()),
			nicknameContains(condition.getNickname())
		};
	}

	private BooleanExpression titleContains(String title) {
		return title != null ? todo.title.contains(title) : null;
	}

	private BooleanExpression createdAtInRange(LocalDateTime from, LocalDateTime to) {
		if (from == null && to == null) return null;
		if (from == null) return todo.createdAt.lt(to);
		if (to == null) return todo.createdAt.goe(from);
		return todo.createdAt.goe(from).and(todo.createdAt.lt(to));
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
