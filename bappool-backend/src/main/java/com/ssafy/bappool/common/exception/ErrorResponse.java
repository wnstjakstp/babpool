package com.ssafy.bappool.common.exception;

import java.util.Map;

/** 모든 실패 응답의 모양: {"code":"NOT_FOUND","message":"...","fieldErrors":{"content":"20자 이상"}} */
public record ErrorResponse(String code, String message, Map<String, String> fieldErrors) {
    public static ErrorResponse of(ErrorCode code, String message) {
        return new ErrorResponse(code.name(), message, null);
    }
}
