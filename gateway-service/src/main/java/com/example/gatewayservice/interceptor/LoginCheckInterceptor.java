package com.example.gatewayservice.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginCheckInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);

        // 세션이 없거나 username 속성이 없다면 비로그인 상태
        if (session == null || session.getAttribute("username") == null) {
            // API 요청인 경우 401 에러 반환 (프론트에서 처리)
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return false;

            // 만약 화면을 리다이렉트 해야 한다면:
            // response.sendRedirect("/login");
            // return false;
        }
        return true;
    }
}