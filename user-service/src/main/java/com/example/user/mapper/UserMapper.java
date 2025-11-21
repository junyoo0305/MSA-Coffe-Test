package com.example.user.mapper;

import com.example.user.dto.UserDto;
import org.apache.ibatis.annotations.Mapper;

// UserMapper.java
@Mapper
public interface UserMapper {
    void save(UserDto userDto); // 회원가입
    UserDto findByUserId(String userId); // 로그인 조회용
}