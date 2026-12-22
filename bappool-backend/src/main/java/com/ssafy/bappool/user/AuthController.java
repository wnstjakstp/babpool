package com.ssafy.bappool.user;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.user.dto.LoginRequest;
import com.ssafy.bappool.user.dto.MeResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    /** API-U02 로그인 → 세션 생성 (JSESSIONID 쿠키) */
    @PostMapping("/login")
    public MeResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        SessionUser user = userService.login(req.email(), req.password());
        HttpSession old = http.getSession(false);
        if (old != null) old.invalidate();                 // 세션 고정 공격 방지
        http.getSession(true).setAttribute(SessionUser.SESSION_KEY, user);
        return userService.getProfile(user.userId(), true);
    }

    /** API-U03 로그아웃 */
    @PostMapping("/logout")
    public void logout(HttpServletRequest http) {
        HttpSession s = http.getSession(false);
        if (s != null) s.invalidate();
    }

    /** API-U04 내 정보 + 신뢰도 */
    @GetMapping("/me")
    public MeResponse me(@LoginUser SessionUser user) {
        return userService.getProfile(user.userId(), true);
    }
}
