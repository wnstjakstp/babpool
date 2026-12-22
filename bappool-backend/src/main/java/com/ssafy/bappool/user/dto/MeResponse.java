package com.ssafy.bappool.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** API-U04 /api/auth/me, U07 공개 프로필 공용 (공개 프로필은 email·role 을 비움) */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeResponse {
    private Long userId;
    private String email;
    private String nickname;
    private String role;
    private String profileImageUrl;
    private BigDecimal trustScore;
    private Integer trustLevel;
    private Long reviewCount;
}
