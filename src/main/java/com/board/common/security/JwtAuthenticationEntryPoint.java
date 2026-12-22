package com.board.common.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.board.common.exception.BusinessException;
import com.board.common.exception.CommonErrorCode;
import com.board.common.exception.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 로그인이 필요한 API에 인증 없이 들어오면 401을 응답한다.
 * 필터 단계라 GlobalExceptionHandler가 직접 잡지 못하므로,
 * 예외를 HandlerExceptionResolver에 넘겨 컨트롤러 예외와 같은 ProblemDetail로 응답한다.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver handlerExceptionResolver;

    // 같은 타입의 Bean이 여러 개라 이름으로 고른다. Lombok 생성자는 @Qualifier를 옮기지 않아 직접 쓴다.
    public JwtAuthenticationEntryPoint(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) {
        boolean tokenExpired = Boolean.TRUE.equals(
                request.getAttribute(JwtAuthenticationFilter.TOKEN_EXPIRED_ATTRIBUTE));
        ErrorCode errorCode = tokenExpired ? CommonErrorCode.TOKEN_EXPIRED : CommonErrorCode.UNAUTHORIZED;

        handlerExceptionResolver.resolveException(request, response, null, new BusinessException(errorCode));
    }
}
