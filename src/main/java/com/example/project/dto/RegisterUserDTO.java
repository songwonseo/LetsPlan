package com.example.project.dto;

import lombok.Data;

@Data
public class RegisterUserDTO {
  private String email;
  private String password;
  private String name;
  private String profileImg;
  private String location;
  private String category;
}
