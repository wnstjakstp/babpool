package com.ssafy.bappool.user;

import com.ssafy.bappool.common.auth.SessionUser;
import com.ssafy.bappool.common.exception.ApiException;
import com.ssafy.bappool.common.exception.ErrorCode;
import com.ssafy.bappool.user.dto.MeResponse;
import com.ssafy.bappool.user.dto.SignupRequest;
import com.ssafy.bappool.user.dto.UpdateMeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /** API-U01 회원가입: users + user_trust 초기 행을 한 트랜잭션으로 */
    @Transactional
    public MeResponse signup(SignupRequest req) {
        if (userMapper.existsByEmail(req.email())) throw new ApiException(ErrorCode.DUPLICATE_EMAIL);
        if (userMapper.existsByNickname(req.nickname())) throw new ApiException(ErrorCode.DUPLICATE_NICKNAME);
        User u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setNickname(req.nickname());
        userMapper.insert(u);
        userMapper.insertInitialTrust(u.getUserId());
        return userMapper.findProfile(u.getUserId());
    }

    /** API-U02 로그인: 비밀번호 확인 후 세션에 넣을 정보를 돌려준다 */
    public SessionUser login(String email, String rawPassword) {
        User u = userMapper.findByEmail(email);
        if (u == null || !passwordEncoder.matches(rawPassword, u.getPasswordHash())) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }
        return new SessionUser(u.getUserId(), u.getNickname(), u.getRole());
    }

    public MeResponse getProfile(Long userId, boolean includeEmail) {
        MeResponse p = userMapper.findProfile(userId);
        if (p == null) throw new ApiException(ErrorCode.NOT_FOUND);
        if (!includeEmail) {          // 남에게 보여줄 땐 이메일·권한을 숨긴다
            p.setEmail(null);
            p.setRole(null);
        }
        return p;
    }

    /** API-U05 */
    @Transactional
    public MeResponse updateMe(Long userId, UpdateMeRequest req) {
        if (req.nickname() != null) {
            User me = userMapper.findById(userId);
            if (!req.nickname().equals(me.getNickname()) && userMapper.existsByNickname(req.nickname())) {
                throw new ApiException(ErrorCode.DUPLICATE_NICKNAME);
            }
        }
        User u = new User();
        u.setUserId(userId);
        u.setNickname(req.nickname());
        u.setProfileImageUrl(req.profileImageUrl());
        userMapper.update(u);
        return userMapper.findProfile(userId);
    }

    /** API-U06 탈퇴 (소프트 삭제). TODO(준서): 이 회원이 후기 쓴 음식점 점수 재계산 → RatingService */
    @Transactional
    public void withdraw(Long userId) {
        userMapper.softDelete(userId);
    }
}
