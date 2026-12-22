package com.ssafy.bappool.common.exception;

/** 서비스 어디서든 throw new ApiException(ErrorCode.X) 로 던지면 GlobalExceptionHandler 가 응답으로 바꾼다. */
public class ApiException extends RuntimeException {
    private final ErrorCode code;

    public ApiException(ErrorCode code) {
        super(code.getMessage());
        this.code = code;
    }
    public ApiException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }
    public ErrorCode getCode() { return code; }
}
