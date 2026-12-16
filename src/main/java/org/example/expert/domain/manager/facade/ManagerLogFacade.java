package org.example.expert.domain.manager.facade;

import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.manager.dto.request.ManagerSaveRequest;
import org.example.expert.domain.manager.dto.response.ManagerSaveResponse;
import org.example.expert.domain.manager.service.ManagerLogService;
import org.example.expert.domain.manager.service.ManagerService;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ManagerLogFacade {

	private final ManagerService managerService;
	private final ManagerLogService managerLogService;

	public ManagerSaveResponse saveManager(AuthUser authUser, long todoId, ManagerSaveRequest managerSaveRequest) {
		Long userId = authUser.getId();
		Long targetUserId = managerSaveRequest.getManagerUserId();

		try {
			ManagerSaveResponse response = managerService.saveManager(authUser, todoId, managerSaveRequest);
			saveLog(()-> managerLogService.saveSuccessLog(
				userId, targetUserId, todoId),
				"success=true userId=%d, targetUserId=%d, todoId=%d".formatted(userId, targetUserId, todoId)
			);
			return response;
		} catch (Exception e) {
			saveLog(()-> managerLogService.saveFailLog(
				userId, targetUserId, todoId, e.getMessage()),
				"success=fail userId=%d, targetUserId=%d, todoId=%d, reason=%s".formatted(userId, targetUserId, todoId, e.getMessage())
			);
			throw e;
		}
	}

	private void saveLog(Runnable runnable, String exLogMsg) {
		try {
			runnable.run();
		} catch (Exception e) {
			log.error("Manager Log 저장 실패 {}", exLogMsg, e);
		}
	}
}