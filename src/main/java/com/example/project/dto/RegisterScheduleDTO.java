package com.example.project.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterScheduleDTO {
  private String title, description;
  private LocalDateTime startDate, endDate;
}
