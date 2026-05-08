package com.example.project.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegisterDTO {
  private Long uid;
  private String email;
  private String password;
  private String name;
  private LocalDateTime regDate, modDate;
}
