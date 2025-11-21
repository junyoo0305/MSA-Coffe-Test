package com.example.user.service;

import com.example.user.dto.UserDto;
import com.example.user.mapper.UserMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

// UserService.java
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    // 회원가입 로직
    @Transactional
    public void signup(UserDto userDto) {
        // 1. 비밀번호 암호화
        String rawPassword = userDto.getPassword();
        String encPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());
        userDto.setPassword(encPassword);

        // 2. DB 저장
        userMapper.save(userDto);
    }

    // 로그인 로직
    public UserDto login(String userId, String password) {
        // 1. ID 조회
        UserDto user = userMapper.findByUserId(userId);

        // 2. 유저가 없거나 비밀번호가 틀리면 null 반환
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            return null;
        }

        return user;
    }
}