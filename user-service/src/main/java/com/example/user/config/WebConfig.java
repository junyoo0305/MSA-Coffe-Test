package com.example.user.config;

import com.example.user.interceptor.LoginCheckInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// WebConfig.java (검문소 위치 설정)
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor())
                .addPathPatterns("/**") // 모든 경로 검사
                .excludePathPatterns(
                        "/",
                        "/users/login",
                        "/users/register",
                        "/api/users/login",
                        "/api/users/register",
                        "/favicon.ico",
                        "/h2-console/**"
                ); // 로그인, 가입은 통과
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000") // 리액트 주소
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true); // ★ 중요: 세션(쿠키) 주고받기 허용
    }
}
