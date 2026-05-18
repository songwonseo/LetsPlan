package com.example.project.controller;

import com.example.project.dto.PageRequestDTO;
import com.example.project.service.PlannersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/planners")
public class PlannersController {
  private final PlannersService plannersService;

  @GetMapping("list")
  public String getPlannersList(Model model, PageRequestDTO pageRequestDTO) {
    model.addAttribute("pageResultDTO", plannersService.getPlannersList(pageRequestDTO));

    return "/planners/list";
  }
}
