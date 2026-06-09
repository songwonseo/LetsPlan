package com.example.project.service;

import com.example.project.dto.*;
import com.example.project.entity.Planners;
import com.example.project.entity.Schedule;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ScheduleService {

  /*플래너즈 안에서 일정 목록 조회*/
  PageResultDTO<ResponseScheduleDTO, Schedule> getScheduleList(Long tid, PageRequestDTO pageRequestDTO);
  /*일정 등록*/
  Long createSchedule(Long tid, Long uid, RegisterScheduleDTO registerScheduleDTO) throws IOException;
  ResponseScheduleDTO get(Long sid);

  default Schedule dtoToEntity(RegisterScheduleDTO registerScheduleDTO) {
    return Schedule.builder()
        .title(registerScheduleDTO.getTitle())
        .description(registerScheduleDTO.getDescription())
        .startDate(registerScheduleDTO.getStartDate())
        .endDate(registerScheduleDTO.getEndDate())
        .build();
  }

  default ResponseScheduleDTO entityToDto(Schedule schedule) {
    return ResponseScheduleDTO.builder()
        .sid(schedule.getSid())
        .planners(schedule.getPlanners())
        .creator(schedule.getCreator())
        .title(schedule.getTitle())
        .description(schedule.getDescription())
        .status(schedule.getScheduleStatus())
        .startDate(schedule.getStartDate())
        .endDate(schedule.getEndDate())
        .regdate(schedule.getRegDate())
        .build();
  }
}
