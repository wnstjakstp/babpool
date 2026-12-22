package com.ssafy.bappool.user;

import com.ssafy.bappool.common.auth.LoginUser;
import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.dto.PageResponse;
import com.ssafy.bappool.review.ReviewService;
import com.ssafy.bappool.review.dto.ReviewResponse;
import com.ssafy.bappool.user.dto.MeResponse;
import com.ssafy.bappool.user.dto.SignupRequest;
import com.ssafy.bappool.user.dto.UpdateMeRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final ReviewService reviewService;

    /** API-U01 회원가입 */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeResponse signup(@Valid @RequestBody SignupRequest req) {
        return userService.signup(req);
    }

    /** API-U05 */
    @PatchMapping("/me")
    public MeResponse updateMe(@LoginUser SessionUser user, @Valid @RequestBody UpdateMeRequest req) {
        return userService.updateMe(user.userId(), req);
    }

    /** API-U06 탈퇴 + 로그아웃 */
    @DeleteMapping("/me")
    public void withdraw(@LoginUser SessionUser user, HttpServletRequest http) {
        userService.withdraw(user.userId());
        var s = http.getSession(false);
        if (s != null) s.invalidate();
    }

    /** API-U07 공개 프로필 */
    @GetMapping("/{userId}")
    public MeResponse profile(@PathVariable Long userId) {
        return userService.getProfile(userId, false);
    }

    /** API-U08 회원이 쓴 후기 */
    @GetMapping("/{userId}/reviews")
    public PageResponse<ReviewResponse> reviews(@PathVariable Long userId,
                                                @RequestParam(required = false) Integer page,
                                                @RequestParam(required = false) Integer size) {
        return reviewService.listByUser(userId, page, size);
    }
}
