package com.example.project.dto;

import lombok.*;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseUserDTO {
  private String email;
  private String name;

}
