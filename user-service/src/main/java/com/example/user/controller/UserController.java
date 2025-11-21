package com.example.user.controller;

import com.example.user.dto.UserDto;
import com.example.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users") // API 경로: localhost:8006/users/...
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 회원가입
    @PostMapping("/register")
    public ResponseEntity<String> signup(@RequestBody UserDto userDto) {
        try {
            userService.signup(userDto);
            return ResponseEntity.status(HttpStatus.CREATED).body("회원가입 성공");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("회원가입 실패");
        }
    }

    // 로그인
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserDto loginReq, HttpSession session) {
        UserDto user = userService.login(loginReq.getUserId(), loginReq.getPassword());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("아이디 또는 비밀번호가 일치하지 않습니다.");
        }

        // ★ 세션에 저장 (비밀번호는 보안상 null 처리 후 저장)
        user.setPassword(null);
        session.setAttribute("LOGIN_USER", user);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "로그인 성공");
        response.put("user", user); // 프론트엔드에 사용자 정보 리턴

        return ResponseEntity.ok(response);
    }

    // 로그아웃
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate(); // Redis 세션 삭제
        return ResponseEntity.ok("로그아웃 성공");
    }

    // 현재 내 정보 확인 (세션 테스트용)
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        UserDto user = (UserDto) session.getAttribute("LOGIN_USER");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        return ResponseEntity.ok(user);
    }
}