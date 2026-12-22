package com.ssafy.bappool.common.exception;

import org.springframework.http.HttpStatus;

/** 명세서 4-4 오류 코드. 새 오류는 여기에 먼저 추가한다. */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요"),
    SELF_HELPFUL(HttpStatus.BAD_REQUEST, "본인 후기에는 도움돼요를 누를 수 없어요"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않아요"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "권한이 없어요"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "대상을 찾을 수 없어요"),
    NO_SUMMARY(HttpStatus.NOT_FOUND, "후기가 5개 모이면 AI 요약이 생겨요"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일이에요"),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "이미 쓰는 닉네임이에요"),
    ALREADY_HELPFUL(HttpStatus.CONFLICT, "이미 도움돼요를 눌렀어요"),
    ALREADY_REPORTED(HttpStatus.CONFLICT, "이미 신고한 후기예요"),
    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "사진은 5MB 이하만 올릴 수 있어요"),
    UNSUPPORTED_FILE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "jpg, png, webp 만 올릴 수 있어요"),
    AI_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "잠시 후 다시 시도해 주세요"),
    NOT_IMPLEMENTED(HttpStatus.NOT_IMPLEMENTED, "아직 구현하지 않은 기능이에요"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했어요");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
    public HttpStatus getStatus() { return status; }
    public String getMessage() { return message; }
}
