package com.example.project.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegisterUserDTO {
  private String email;
  private String password;
  private String name;
}
