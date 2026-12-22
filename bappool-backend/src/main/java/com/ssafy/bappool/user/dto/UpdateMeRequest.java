package com.ssafy.bappool.user.dto;

import jakarta.validation.constraints.Size;

/** 보낸 값만 바꾼다 (PATCH). null 이면 그대로 */
public record UpdateMeRequest(@Size(min = 2, max = 12) String nickname, @Size(max = 300) String profileImageUrl) {}
