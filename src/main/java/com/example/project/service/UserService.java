package com.example.project.service;

import com.example.project.dto.RegisterDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.entity.User;
import com.example.project.entity.UserRole;
import com.example.project.entity.UserStatus;

public interface UserService {
  Long registerUser(RegisterDTO registerDTO);

  default User dtoToEntity(RegisterDTO registerDTO) {
    return User.builder()
        .email(registerDTO.getEmail())
        .password(registerDTO.getPassword())
        .name(registerDTO.getName())
        .role(UserRole.USER)
        .status(UserStatus.INACTIVE)
        .build();
  }

  default ResponseUserDTO entityToDto(User user) {
    return ResponseUserDTO.builder()
        .email(user.getEmail())
        .name(user.getName())
        .build();
  }
}
