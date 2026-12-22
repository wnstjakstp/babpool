package com.ssafy.bappool.common.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러 파라미터에 붙이면 세션의 로그인 사용자가 들어온다.
 * required=false 면 비로그인일 때 null (예: 챗봇, 목록에서 '내가 찜했나' 표시).
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginUser {
    boolean required() default true;
}
