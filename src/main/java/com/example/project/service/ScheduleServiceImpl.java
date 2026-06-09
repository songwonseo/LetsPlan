package com.example.project.service;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.PageResultDTO;
import com.example.project.dto.RegisterScheduleDTO;
import com.example.project.dto.ResponseScheduleDTO;
import com.example.project.entity.*;
import com.example.project.repository.PlannersRepository;
import com.example.project.repository.ScheduleParticipantRepository;
import com.example.project.repository.ScheduleRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;

@Service
@Log4j2
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {
  private final PlannersRepository plannersRepository;
  private final ScheduleParticipantRepository scheduleParticipantRepository;
  private final ScheduleRepository scheduleRepository;
  private final UserRepository userRepository;

  @Override
  public ResponseScheduleDTO get(Long sid){
    Optional<Schedule> result = scheduleRepository.findById(sid);
    if(result.isPresent()) return entityToDto(result.get());
    return null;
  }

  @Override
  public PageResultDTO<ResponseScheduleDTO, Schedule> getScheduleList(Long tid, PageRequestDTO pageRequestDTO) {
    // 동적 검색이 없을 경우
    Page<Schedule> result = scheduleRepository.findByPlanners_Tid(tid,
        pageRequestDTO.getPageable(Sort.by("sid").descending()));

    // 동적 검색이 있는 경우
//    Page<Schedule> page = scheduleRepository.searchPage(
//        pageRequestDTO.getKeyword(),
//        pageRequestDTO.getPageable(Sort.by("sid").descending())
//    );

//    //ScheduleService에 default 정의
    Function<Schedule, ResponseScheduleDTO> fn = this::entityToDto;

    System.out.println(new PageResultDTO<>(result, fn));
    return new PageResultDTO<>(result, fn); // 동적 검색 無
//    return new PageResultDTO<>(page, fn);     // 동적 검색 有
  }

  //관언시 잘 쓰겠습니다
  @Override
  public Long createSchedule(@RequestParam Long tid, Long uid, RegisterScheduleDTO registerScheduleDTO) throws IOException {
//    if (scheduleRepository.existsByName(registerScheduleDTO.getName())) {
//      throw new IllegalArgumentException("이미 사용 중인 이름입니다.");
//    }
//
//    validateImage(plannersThumbnail);
//    validateImage(plannersBanner);
//
//    registerPlannersDTO.setPlannersThumbnail("/img/thumbnail.png");
//    registerPlannersDTO.setPlannersBanner("/img/banner.png");
//
//    if (plannersThumbnail != null && !plannersThumbnail.isEmpty()) {
//      registerPlannersDTO.setPlannersThumbnail(savePlannersImage(
//          plannersThumbnail, uploadPath, "thumbnail", "/plannersThumbnail/"));
//    }
//
//    if (plannersBanner != null && !plannersBanner.isEmpty()) {
//      registerPlannersDTO.setPlannersBanner(savePlannersImage(
//          plannersBanner, uploadPath, "banner", "/plannersBanner/"));
//    }

    Schedule schedule = dtoToEntity(registerScheduleDTO);
    Optional<User> user = userRepository.findById(uid);
    Optional<Planners> planners = plannersRepository.findById(tid);
    schedule.setPlanners(planners.get());
    schedule.setCreator(user.get());
    schedule.setScheduleStatus(ScheduleStatus.SCHEDULED);

    scheduleRepository.save(schedule);
    if(schedule.getSid()!=null){
      ScheduleParticipant scheduleParticipant = ScheduleParticipant.builder()
          .user(user.get())
          .schedule(schedule)
          .build();
      scheduleParticipantRepository.save(scheduleParticipant);
    }

    return schedule.getSid();
  }


}
