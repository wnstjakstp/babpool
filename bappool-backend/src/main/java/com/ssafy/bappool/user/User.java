package com.ssafy.bappool.user;

import lombok.Data;
import java.time.LocalDateTime;

/** users 테이블 한 행 (T01) */
@Data
public class User {
    private Long userId;
    private String email;
    private String passwordHash;
    private String nickname;
    private String role;
    private String profileImageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
