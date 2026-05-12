package com.example.project.dto;

import com.example.project.entity.PlannersStatus;
import lombok.*;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsePlannersDTO {
  private Long tid;
  private String name;
  private String description;
  private int population;
  private PlannersStatus status;
  private String location;
  private String category;
}
