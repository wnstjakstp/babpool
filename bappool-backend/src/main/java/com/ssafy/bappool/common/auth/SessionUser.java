package com.ssafy.bappool.common.auth;

import java.io.Serializable;

/** 로그인 성공 시 세션("LOGIN_USER")에 넣는 최소 정보. 비밀번호 등은 절대 넣지 않는다. */
public record SessionUser(Long userId, String nickname, String role) implements Serializable {
    public static final String SESSION_KEY = "LOGIN_USER";
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
