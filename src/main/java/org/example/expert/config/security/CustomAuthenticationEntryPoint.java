package org.example.expert.config.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException authException) throws IOException, ServletException {

		JwtError jwtError = (JwtError)request.getAttribute(JwtError.ATTRIBUTE_NAME);
		if (jwtError == null) {
			jwtError = JwtError.NOT_EXIST;
		}

		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(jwtError.getStatus().value());

		Map<String, Object> body = Map.of(
			"status", jwtError.getStatus().name(),
			"code", jwtError.getStatus().value(),
			"message", jwtError.getMessage()
		);

		objectMapper.writeValue(response.getWriter(), body);
	}
}