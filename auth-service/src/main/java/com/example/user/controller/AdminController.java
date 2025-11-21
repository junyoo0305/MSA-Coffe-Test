package com.example.user.controller;

import com.example.user.dto.UserDto;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
// 경로를 HTML의 JS와 일치시킵니다. (/api/admin -> /api/admin/users)
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    // === 1. 조회: User 엔티티 리스트를 UserDto 리스트로 변환하여 반환 ===
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userRepository.findAll().stream()
                .map(UserDto::fromEntity) // 엔티티 -> DTO 변환
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // === 2. 수정: 요청 바디를 UserDto로 받음 ===
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        // DTO의 데이터로 기존 사용자 정보 업데이트
        existingUser.setUsername(userDto.getUsername());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setRole(userDto.getRole());
        // 비밀번호는 DTO에 없으므로 수정되지 않아 안전합니다.

        userRepository.save(existingUser);
        return ResponseEntity.ok().build();
    }

    // === 3. 삭제: 기존 코드 그대로 유지 ===
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        // (선택 사항) 존재 여부 확인 후 삭제하면 더 안전합니다.
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}