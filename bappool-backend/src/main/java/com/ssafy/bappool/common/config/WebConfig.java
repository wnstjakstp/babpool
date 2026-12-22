package com.ssafy.bappool.common.config;

import com.ssafy.bappool.common.auth.AdminInterceptor;
import com.ssafy.bappool.common.auth.LoginUserArgumentResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${bappool.upload-dir}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminInterceptor()).addPathPatterns("/api/admin/**");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new LoginUserArgumentResolver());
    }

    /** 업로드한 사진을 /uploads/** 주소로 보여준다 */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);   // 폴더가 없으면 먼저 만든다 (없으면 주소 끝 / 가 빠져 사진을 못 찾음)
        } catch (IOException e) {
            throw new IllegalStateException("업로드 폴더를 만들 수 없어요: " + dir, e);
        }
        String location = dir.toUri().toString();
        if (!location.endsWith("/")) location += "/";   // 폴더 주소는 반드시 / 로 끝나야 한다
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }

    /** Vite 프록시를 쓰면 필요 없지만, 직접 8080 을 부를 때를 대비해 열어 둔다 (세션 쿠키 → allowCredentials) */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowCredentials(true);
    }
}
