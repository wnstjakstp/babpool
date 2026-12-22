package com.ssafy.bappool.common.auth;

import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class LoginUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter p) {
        return p.hasParameterAnnotation(LoginUser.class) && p.getParameterType().equals(SessionUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter p, ModelAndViewContainer mav,
                                  NativeWebRequest web, WebDataBinderFactory binder) {
        HttpServletRequest req = web.getNativeRequest(HttpServletRequest.class);
        HttpSession session = req == null ? null : req.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        boolean required = p.getParameterAnnotation(LoginUser.class).required();
        if (user == null && required) throw new ApiException(ErrorCode.UNAUTHORIZED);
        return user;
    }
}
