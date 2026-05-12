package com.example.project.service;

import com.example.project.dto.LoginDTO;
import com.example.project.dto.RegisterUserDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.entity.User;
import com.example.project.entity.UserRole;
import com.example.project.entity.UserStatus;

public interface UserService {
  Long registerUser(RegisterUserDTO registerUserDTO);

  ResponseUserDTO login(LoginDTO loginDTO);

  default User dtoToEntity(RegisterUserDTO registerUserDTO) {
    return User.builder()
        .email(registerUserDTO.getEmail())
        .password(registerUserDTO.getPassword())
        .name(registerUserDTO.getName())
        .role(UserRole.USER)
        .status(UserStatus.ACTIVE)
        .build();
  }

  default ResponseUserDTO entityToDto(User user) {
    return ResponseUserDTO.builder()
        .uid(user.getUid())
        .email(user.getEmail())
        .name(user.getName())
        .build();
  }
}
