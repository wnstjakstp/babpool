package com.ssafy.bappool.common.config;

import com.ssafy.bappool.common.auth.LoginUser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI 설정. http://localhost:8080/swagger-ui.html
 * 로그인(POST /api/auth/login)을 먼저 실행하면 브라우저가 세션 쿠키를 들고 있어서
 * 같은 화면에서 "로그인 필요" API 도 바로 테스트할 수 있다.
 */
@Configuration
public class OpenApiConfig {

    static {
        // @LoginUser SessionUser 는 세션에서 꺼내는 값이라 Swagger 입력칸에서 숨긴다
        SpringDocUtils.getConfig().addAnnotationsToIgnore(LoginUser.class);
    }

    @Bean
    public OpenAPI bappoolOpenApi() {
        return new OpenAPI().info(new Info()
                .title("밥풀(POOL) API")
                .description("신뢰도 가중 평점 맛집 서비스. 로그인 테스트 계정: junseo@bappool.com / pool1234")
                .version("1.0"));
    }
}
