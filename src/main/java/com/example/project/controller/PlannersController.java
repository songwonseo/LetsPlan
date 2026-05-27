package com.example.project.controller;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.RegisterPlannersDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.PlannersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/planners")
public class PlannersController {
  @Value("${com.example.upload.path}")
  private String uploadPath;

  private final PlannersService plannersService;

  @GetMapping("list")
  public String getPlannersList(Model model, PageRequestDTO pageRequestDTO, @AuthenticationPrincipal AuthUserDTO user) {
    Long uid = user != null ? user.getUid() : null;

    model.addAttribute("pageResultDTO", plannersService.getPlannersList(pageRequestDTO, uid));

    return "/planners/list";
  }

  @GetMapping("create")
  public String createPlanners(@AuthenticationPrincipal AuthUserDTO user, Model model) {

    return "/planners/create";
  }

  @PostMapping("create")
  public String createPlanners(@AuthenticationPrincipal AuthUserDTO user, Model model, RegisterPlannersDTO registerPlannersDTO,
                               @RequestParam(value = "plannersThumbnailFile", required = false) MultipartFile plannersThumbnail,
                               @RequestParam(value = "plannersBannerFile", required = false) MultipartFile plannersBanner) {

    try {
      plannersService.createPlanners(registerPlannersDTO, user.getUid(), plannersThumbnail, plannersBanner, uploadPath);
    } catch (IllegalArgumentException | IOException e) {
      return "redirect:/planners/create?createError=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
    }

    return "redirect:/planners/list";
  }
}
