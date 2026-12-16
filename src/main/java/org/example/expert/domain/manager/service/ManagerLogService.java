package org.example.expert.domain.manager.service;

import org.example.expert.domain.manager.entity.ManagerLog;
import org.example.expert.domain.manager.repository.ManagerLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ManagerLogService {

	private final ManagerLogRepository managerLogRepository;

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSuccessLog(Long userId, Long targetUserId, Long todoId) {
		managerLogRepository.save(ManagerLog.builder()
			.userId(userId)
			.targetUserId(targetUserId)
			.todoId(todoId)
			.success(true)
			.failReason(null)
			.build()
		);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveFailLog(Long userId, Long targetUserId, Long todoId, String failReason) {
		managerLogRepository.save(ManagerLog.builder()
			.userId(userId)
			.targetUserId(targetUserId)
			.todoId(todoId)
			.success(false)
			.failReason(failReason)
			.build()
		);
	}
}