package com.example.gatewayservice.filter;

// import com.example.gatewayservice.util.JwtUtil; // JwtUtil 필요 (주석 해제)
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthCheckFilter implements GlobalFilter, Ordered {

    // private final JwtUtil jwtUtil; // JwtUtil 주입 (주석 해제)

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        log.info("🚨 Incoming PATH: {}", path);

        // 1. 검사 제외 경로 설정 (로그인, 회원가입, 정적 리소스 등)
        if (path.startsWith("/api/auth") || path.startsWith("/auth") || path.startsWith("/login") || path.startsWith("/register") ||
                path.startsWith("/css") || path.startsWith("/js") || path.startsWith("/images")) {
            return chain.filter(exchange); // 통과
        }

        // 2. 쿠키에서 토큰 추출
        HttpCookie cookie = request.getCookies().getFirst("accessToken");
        String token = (cookie != null) ? cookie.getValue() : null;
        log.info("요청 경로: {}, 토큰 존재 여부: {}", path, token != null);

        // 3. 토큰이 없거나 유효하지 않으면 401 에러
        // if (token == null || !jwtUtil.validateToken(token)) { // JwtUtil 검증 로직 (주석 해제)
        if (token == null) { // 임시 테스트용
            return onError(exchange, "인증 토큰이 없습니다.", HttpStatus.UNAUTHORIZED);
        }

        // (선택) 관리자 권한 체크 로직 추가 가능
        // String role = jwtUtil.extractRole(token);
        // if (path.startsWith("/api/admin") && !"ADMIN".equals(role)) { ... }

        // 4. 검증 통과 시 다음 필터로 진행
        return chain.filter(exchange);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        log.error(err);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // 필터 실행 순서 (우선순위 높음)
    }
}