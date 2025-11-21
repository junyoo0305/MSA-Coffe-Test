package com.example.user.service;


import com.example.user.dto.LoginRequest;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    // private final JwtUtil jwtUtil; // 제거

    // 암호화 인코더 제거 (평문 비교용)
    // private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 반환 타입을 User 엔티티로 변경하여 컨트롤러에게 사용자 정보를 넘김
    public User login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // ★ 중요: 암호화 없이 평문 비밀번호 비교 ★
        // 실제 운영 환경에서는 절대 이렇게 하면 안 되지만, 프로젝트 데모용으로는 가능합니다.
        // DB에 저장된 비밀번호도 암호화되지 않은 상태여야 합니다.
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        // 토큰 생성 부분 제거
        // String token = jwtUtil.generateToken(user.getUsername());
        // return new LoginResponse(token, user.getUsername(), user.getRole());

        return user; // 로그인 성공한 사용자 객체 반환
    }
}