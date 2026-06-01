package com.example.project.controller;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.RegisterPlannersDTO;
import com.example.project.dto.ResponsePlannersDTO;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.FavoriteService;
import com.example.project.service.PlannersService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/planners")
public class PlannersController {
  @Value("${com.example.upload.path}")
  private String uploadPath;

  private final PlannersService plannersService;
  private final FavoriteService favoriteService;

  @GetMapping("/list")
  public String getPlannersList(Model model, PageRequestDTO pageRequestDTO, @AuthenticationPrincipal AuthUserDTO user) {
    Long uid = user != null ? user.getUid() : null;

    model.addAttribute("pageRequestDTO", pageRequestDTO);
    model.addAttribute("pageResultDTO", plannersService.getPlannersList(pageRequestDTO, uid));

    return "/planners/list";
  }

  @GetMapping("/create")
  public String createPlanners(@AuthenticationPrincipal AuthUserDTO user, Model model) {

    return "/planners/create";
  }

  @PostMapping("/create")
  public String createPlanners(@AuthenticationPrincipal AuthUserDTO user, Model model, RegisterPlannersDTO registerPlannersDTO,
                               @RequestParam(value = "plannersThumbnailFile", required = false) MultipartFile plannersThumbnail,
                               @RequestParam(value = "plannersBannerFile", required = false) MultipartFile plannersBanner,
                               RedirectAttributes ra) {

    try {
      Long newPlanners = plannersService.createPlanners(registerPlannersDTO, user.getUid(), plannersThumbnail, plannersBanner, uploadPath);
      ra.addAttribute("tid", newPlanners);
    } catch (IllegalArgumentException | IOException e) {
      return "redirect:/planners/create?createError=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
    }

    return "redirect:/planners";
  }

  @GetMapping("/popular")
  @ResponseBody
  public ResponseEntity<List<ResponsePlannersDTO>> getPopularPlannersList(@AuthenticationPrincipal AuthUserDTO user) {
    Long uid = user != null ? user.getUid() : null;

    return new ResponseEntity<>(plannersService.getPopularPlanners(uid), HttpStatus.OK);
  }

  @GetMapping("/recommend")
  @ResponseBody
  public ResponseEntity<List<ResponsePlannersDTO>> getRecommendedPlannersList(@AuthenticationPrincipal AuthUserDTO user) {
    Long uid = user != null ? user.getUid() : null;

    return new ResponseEntity<>(plannersService.getRecommendedPlanners(uid), HttpStatus.OK);
  }

  @GetMapping
  public String getPlannersDetail(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("tid") Long tid,
                                  Model model, PageRequestDTO pageRequestDTO) {
    Long uid = user != null? user.getUid() : null;
    return getPlannersDTO(tid, model, "main_temp", uid);
  }

  private String getPlannersDTO(Long tid, Model model, String suffix, Long uid) {
    //플래너즈 정보
    ResponsePlannersDTO responsePlannersDTO = plannersService.getPlannersById(tid);
    if (responsePlannersDTO != null) {
      if (responsePlannersDTO.getPlannersBanner().equals("/img/banner.png"))
        responsePlannersDTO.setPlannersBanner("https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?auto=format&fit=crop&w=1800&q=80");
      if (responsePlannersDTO.getPlannersThumbnail().equals("/img/thumbnail.png"))
        responsePlannersDTO.setPlannersThumbnail("/img/empty_thumbnail.png");
      model.addAttribute("plannersDTO", responsePlannersDTO);
      model.addAttribute("memberList",plannersService.getPlannersUserByTid(tid));
//      model.addAttribute("", plannersService.memberList(tid));
      //좋아요 조회
      if(uid!=null&&favoriteService.get(uid).contains(tid)) model.addAttribute("active","active");
      return "planners/" + suffix;
    }
    return "redirect:/planners/list";
  }

  @GetMapping("member")
  public String getMemberAll(@RequestParam("tid") Long tid, Model model, PageRequestDTO pageRequestDTO){

    return getPlannersDTO(tid, model, "member", null);
  }

  @GetMapping("review")
  public String getReviewAll(@RequestParam("tid") Long tid, Model model, PageRequestDTO pageRequestDTO){
    //해당 tid에 속한 일정과 리뷰를 다 불러와야 함 (tid로 일정 검색->한 결과에서 리뷰 검색 (일정별 그룹핑, 리뷰 modDate내림차순), 일정 modDate 내림차순)
    //일정 테이블에서 tid는 planners_id
    //리뷰 테이블(schedule_comment) 테이블에서 sid는 schedule_id
    // ResponsePlannersDTO responsePlannersDTO = plannersService.getPlansByTid(tid);
    return getPlannersDTO(tid, model, "review", null);
  }

  @GetMapping("admin")
  public String getAdminPage(@RequestParam("tid") Long tid, Model model, PageRequestDTO pageRequestDTO) {
    
    return getPlannersDTO(tid, model, "admin", null);
  }
}
