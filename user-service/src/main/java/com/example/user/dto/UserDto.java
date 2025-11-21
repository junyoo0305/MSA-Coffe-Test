package com.example.user.dto;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@Data
@ToString
public class UserDto implements Serializable {
    // Redis 세션에 저장하려면 implements Serializable 필수
    private static final long serialVersionUID = 1L;

    private Long id;            // PK
    private String userId;      // 로그인 ID
    private String password;    // 암호화된 비밀번호
    private String name;        // 사용자 이름
    private String email;       // 이메일
}