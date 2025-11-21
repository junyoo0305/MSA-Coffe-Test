package com.example.user.controller;

import com.example.user.dto.ChangePasswordRequest;
import com.example.user.dto.LoginRequest;
import com.example.user.dto.RegisterRequest;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import com.example.user.service.AuthService;
import com.example.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil; // JwtUtil 주입 (주석 해제)

    // ★★★ 비밀번호 암호화 도구 생성 ★★★
    // 스프링 빈으로 등록해서 주입받아도 되지만, 간단하게 여기서 직접 생성해도 됩니다.
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // === 로그인 (WebFlux) ===
    @PostMapping("/login")
    public Mono<ResponseEntity<?>> login(@RequestBody LoginRequest loginRequest, ServerWebExchange exchange) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // ★★★ 수정된 부분: 평문 비밀번호끼리 비교합니다. ★★★
        // loginRequest.getPassword(): 사용자가 입력한 평문 비밀번호 ("admin")
        // user.getPassword(): DB에 저장된 평문 비밀번호 ("admin")
        if (!loginRequest.getPassword().equals(user.getPassword())) {
            return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("아이디 또는 비밀번호가 잘못되었습니다."));
        }

        // --- (이하 토큰 생성 및 쿠키 발급 로직은 기존과 동일) ---
//         String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        String token = "dummy-token-" + user.getUsername(); // 임시 토큰

        ResponseCookie jwtCookie = ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(false) // 로컬 테스트용
                .path("/")
                .maxAge(Duration.ofHours(1))
                .sameSite("Lax")
                .build();

        exchange.getResponse().addCookie(jwtCookie);

        return Mono.just(ResponseEntity.ok(Map.of(
                "message", "로그인 성공",
                "username", user.getUsername(),
                "role", user.getRole()
        )));
    }

    // === 로그아웃 (WebFlux) ===
    @PostMapping("/logout")
    public Mono<ResponseEntity<String>> logout(ServerWebExchange exchange) {
        // 만료된 쿠키를 덮어씌워서 삭제 효과
        ResponseCookie deleteCookie = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0) // 즉시 만료
                .build();
        exchange.getResponse().addCookie(deleteCookie);
        return Mono.just(ResponseEntity.ok("로그아웃 되었습니다."));
    }

    // === 회원가입 (WebFlux) ===
    @PostMapping("/register")
    public Mono<ResponseEntity<String>> register(@RequestBody RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return Mono.just(ResponseEntity.badRequest().body("이미 존재하는 사용자명입니다."));
        }
        User user = new User();
        user.setUsername(registerRequest.getUsername());

        // ★★★ 수정된 부분: 회원가입 시 평문 비밀번호를 저장합니다. ★★★
        user.setPassword(registerRequest.getPassword());

        user.setEmail(registerRequest.getEmail());
        user.setRole("USER");
        userRepository.save(user);
        return Mono.just(ResponseEntity.ok("회원가입 성공"));
    }

    @PutMapping("/users/{id}")
    public Mono<ResponseEntity<String>> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> updates) {

        return Mono.fromCallable(() -> userRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalUser -> {

                    if (optionalUser.isEmpty()) {
                        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("사용자를 찾을 수 없습니다."));
                    }

                    User user = optionalUser.get();

                    // 업데이트
                    if (updates.containsKey("username")) user.setUsername(updates.get("username"));
                    if (updates.containsKey("email")) user.setEmail(updates.get("email"));
                    if (updates.containsKey("role")) user.setRole(updates.get("role"));

                    // 저장
                    return Mono.fromCallable(() -> userRepository.save(user))
                            .subscribeOn(Schedulers.boundedElastic())
                            .then(Mono.just(ResponseEntity.ok("사용자 정보가 성공적으로 수정되었습니다.")));
                });
    }

    // === 기존 사용자 삭제 메서드 (이것도 함께 추가해주세요!) ===
    @DeleteMapping("/users/{id}")
    public Mono<ResponseEntity<String>> deleteUser(@PathVariable Long id) {

        return Mono.fromCallable(() -> userRepository.existsById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("사용자를 찾을 수 없습니다."));
                    }

                    return Mono.fromRunnable(() -> userRepository.deleteById(id))
                            .subscribeOn(Schedulers.boundedElastic())
                            .then(Mono.just(ResponseEntity.ok("사용자가 성공적으로 삭제되었습니다.")));
                });
    }

    @PostMapping("/changepassword")
    public Mono<ResponseEntity<String>> changePassword(@RequestBody ChangePasswordRequest request) {
        // 1. 사용자명으로 DB에서 사용자 찾기
        // (userRepository.findByUsername이 Optional<User>를 반환한다고 가정)
        return Mono.justOrEmpty(userRepository.findByUsername(request.getUsername()))
                .flatMap(user -> {
                    // 2. 현재 비밀번호가 맞는지 확인 (평문 비교)
                    // ▼▼▼ 수정된 부분: 괄호 위치를 바로잡았습니다. ▼▼▼
                    if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                        // 틀리면 에러 메시지 반환
                        return Mono.just(ResponseEntity.badRequest().body("현재 비밀번호가 일치하지 않습니다."));
                    }

                    // 3. 맞으면 새 비밀번호로 변경 (평문 저장)
                    user.setPassword(request.getNewPassword());

                    // 4. DB에 저장하고 성공 메시지 반환 (★ 핵심 수정 부분 ★)
                    // 블로킹 작업인 save를 fromCallable로 감싸서 실행을 지연시킵니다.
                    return Mono.fromCallable(() -> userRepository.save(user))
                            // 블로킹 IO 작업은 전용 스레드 풀에서 실행하여 메인 스레드 차단을 방지합니다.
                            .subscribeOn(Schedulers.boundedElastic())
                            // 저장 작업이 완료되면(then), 성공 메시지를 반환합니다.
                            .then(Mono.just(ResponseEntity.ok("비밀번호가 성공적으로 변경되었습니다.")));
                })
                // 사용자를 찾을 수 없는 경우 처리
                .switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body("사용자를 찾을 수 없습니다.")));
    }
}