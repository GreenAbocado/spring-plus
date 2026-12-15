package org.example.expert.config.security;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum JwtError {

	NOT_EXIST(HttpStatus.UNAUTHORIZED, "토큰이 존재하지 않습니다."),
	INVALID(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
	EXPIRED(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다.");

	private final HttpStatus status;
	private final String message;

	public static final String ATTRIBUTE_NAME = "jwtError";
}