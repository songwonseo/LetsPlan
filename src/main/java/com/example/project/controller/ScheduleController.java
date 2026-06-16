package com.example.project.controller;

import com.example.project.dto.*;
import com.example.project.entity.Schedule;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.FavoriteService;
import com.example.project.service.PlannersService;
import com.example.project.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/planners/schedule")
public class ScheduleController {

  private final String prefix = "/planners/schedule/";

  @Value("${com.example.upload.path}")
  private String uploadPath;

  private final PlannersService plannersService;
  private final ScheduleService scheduleService;
  private final FavoriteService favoriteService;

  private void getPlannersDTO(Long tid, Model model, @AuthenticationPrincipal AuthUserDTO user) {
    // 플래너즈 정보
    ResponsePlannersDTO responsePlannersDTO = plannersService.getPlannersById(tid);
    // 로그인 유저 식별
    Long uid = user != null ? user.getUid() : null;
    if (responsePlannersDTO != null) {
      model.addAttribute("plannersModifyThumbnail", responsePlannersDTO.getPlannersThumbnail());
      model.addAttribute("plannersModifyBanner", responsePlannersDTO.getPlannersBanner());

      if (responsePlannersDTO.getPlannersBanner().equals("/img/banner.png"))
        responsePlannersDTO.setPlannersBanner(
            "https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=1800&q=80");
      if (responsePlannersDTO.getPlannersThumbnail().equals("/img/thumbnail.png"))
        responsePlannersDTO.setPlannersThumbnail("/img/empty_thumbnail.png");
      model.addAttribute("plannersDTO", responsePlannersDTO);
      model.addAttribute("isMember", plannersService.isMember(tid, uid));
      // model.addAttribute("memberList",plannersService.getPlannersUserByTid(tid));
      // 식별한 유저를 통해 찜하기 여부 제출
      if (uid != null && favoriteService.get(uid).contains(tid))
        model.addAttribute("active", "active");
    }
  }

  @GetMapping({ "", "/", "board" })
  public String list(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("tid") Long tid, Model model,
      PageRequestDTO pageRequestDTO) {

    PageResultDTO<ResponseScheduleDTO, Schedule> result = scheduleService.getScheduleList(tid, pageRequestDTO);

    getPlannersDTO(tid, model, user);

    model.addAttribute("scheduleList", result);

    return prefix + "board";
  }

  @GetMapping("view")
  @ResponseBody
  public ResponseEntity<Map<String, String>> getSchedule(@RequestParam Long sid) {
    ResponseScheduleDTO result = scheduleService.get(sid);
    Map<String, String> response = new HashMap<>();
    if (result != null) {
      response.put("일정명", result.getTitle());
      response.put("상세", result.getDescription());
      response.put("시작날짜", result.getStartDate().toLocalDate().toString());
      response.put("종료날짜", result.getEndDate().toLocalDate().toString());
      response.put("주최자", result.getCreator());
      response.put("프로필", result.getCreatorProfile());

      return ResponseEntity.ok(response);
    }
    return null;
  }

  // 일정 등록 작성
  @GetMapping("invite")
  public String createPlan(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("tid") Long tid, Model model,
      PageRequestDTO pageRequestDTO) {
    // 플래너즈 DTO
    getPlannersDTO(tid, model, user);
    return prefix + "invite";
  }

  @PostMapping("invite")
  public String submitPlan(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("tid") Long tid, Model model,
      @RequestParam(value = "scheduleThumbnailFile", required = false) MultipartFile scheduleThumbnail,
      RegisterScheduleDTO registerScheduleDTO, PageRequestDTO pageRequestDTO) {

    try {
      scheduleService.createSchedule(tid, user.getUid(), registerScheduleDTO, scheduleThumbnail, uploadPath);

    } catch (IllegalArgumentException | IOException e) {

      return "redirect:/planners/schedule/invite?createError="
          + URLEncoder.encode(
              e.getMessage(),
              StandardCharsets.UTF_8);
    }

    return "redirect:/planners/schedule?tid=" + tid;
  }

  @GetMapping({ "editor" })
  public String editon(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("tid") Long tid, Model model,
      PageRequestDTO pageRequestDTO) {

    // PageResultDTO<ResponseScheduleDTO, Schedule> result = scheduleService.getScheduleList(tid, pageRequestDTO);  findyBySid

    getPlannersDTO(tid, model, user);

    // 여기에 scheduleRepo에서 sid로 find한 모델전송
    // model.addAttribute("scheduleList", result);

    return prefix + "editorTemp";
  }

  // 일정 관리 페이지 : 방장
  // @GetMapping("admin")

  // 일정 확정 페이지 : 오늘 이후의 !
  // @GetMapping("print")
}
