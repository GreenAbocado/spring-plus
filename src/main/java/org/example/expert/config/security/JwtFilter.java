package org.example.expert.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.user.enums.UserRole;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class JwtFilter implements Filter {

    private final JwtUtil jwtUtil;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String token = jwtUtil.substringToken(httpRequest.getHeader("Authorization"));

		// 토큰 없을 경우 우선 통과. 보호 API는 AuthorizationFilter에서 막힌 후 커스텀에서 예외처리
        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        try {
            // JWT 유효성 검사와 claims 추출
            Claims claims = jwtUtil.extractClaims(token);

			AuthUser authUser = new AuthUser(Long.parseLong(claims.getSubject()), claims.get("email", String.class),
				claims.get("nickname", String.class), UserRole.of(claims.get("userRole", String.class)));

			Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(authUser, null,
				List.of(new SimpleGrantedAuthority("ROLE_"+claims.get("userRole"))));

			SecurityContextHolder.getContext().setAuthentication(authentication);

		} catch (ExpiredJwtException e) {
			httpRequest.setAttribute(JwtError.ATTRIBUTE_NAME, JwtError.EXPIRED);
		} catch (JwtException | IllegalArgumentException e) {
			log.warn("Invalid Jwt");
			httpRequest.setAttribute(JwtError.ATTRIBUTE_NAME, JwtError.INVALID);
		}

		chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}
