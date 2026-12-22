package com.ssafy.bappool.common.auth;

import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** /api/admin/** 처럼 '경로 전체'가 로그인 필요할 때 쓴다. 개별 API 는 @LoginUser 로 충분하다. */
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(SessionUser.SESSION_KEY) == null) {
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }
        return true;
    }
}
