package com.example.project.dto;

import com.example.project.entity.Planners;
import com.example.project.entity.ScheduleStatus;
import com.example.project.entity.User;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseScheduleDTO {
  private long sid;
  private String title, description;
  private String creator;
  private String creatorProfile;
  private int maxPopulation, population;
  private String scheduleThumbnail;
  private LocalDateTime startDate, endDate;
  private String plannersName;
  private ScheduleStatus status;
  private LocalDateTime regdate;
}
