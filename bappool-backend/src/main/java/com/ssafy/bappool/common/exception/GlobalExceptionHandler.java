package com.ssafy.bappool.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

/** 예외를 명세서 4-4 의 오류 형식 하나로 바꾼다. 스택·SQL 은 응답에 넣지 않고 로그에만 (N06). */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException e) {
        ErrorCode c = e.getCode();
        return ResponseEntity.status(c.getStatus()).body(ErrorResponse.of(c, e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        ErrorCode c = ErrorCode.VALIDATION_ERROR;
        return ResponseEntity.status(c.getStatus()).body(new ErrorResponse(c.name(), c.getMessage(), fields));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFileSize(MaxUploadSizeExceededException e) {
        ErrorCode c = ErrorCode.FILE_TOO_LARGE;
        return ResponseEntity.status(c.getStatus()).body(ErrorResponse.of(c, c.getMessage()));
    }

    /** UNIQUE / 복합 PK 위반 (중복 도움돼요 등) 중 서비스에서 못 잡은 것 */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateKeyException e) {
        log.warn("duplicate key", e);
        ErrorCode c = ErrorCode.VALIDATION_ERROR;
        return ResponseEntity.status(409).body(ErrorResponse.of(c, "이미 처리된 요청이에요"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleEtc(Exception e) {
        log.error("unexpected error", e);
        ErrorCode c = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(c.getStatus()).body(ErrorResponse.of(c, c.getMessage()));
    }
}
