package com.example.project.controller;

import com.example.project.dto.RegisterUserDTO;
import com.example.project.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

  @Value("${com.example.upload.path}")
  private String uploadPath;

  private final UserService userService;

  @GetMapping("/login")
  public String login(@RequestParam(value = "error", required = false) String error, Model model) {
    if (error != null) {
      model.addAttribute("errorMessage", "이메일 또는 비밀번호를 확인해주세요.");
    }
    return "user/login";
  }

  @GetMapping("/register")
  public String register() {
    return "user/register";
  }

  @PostMapping("/register")
  public String register(RegisterUserDTO registerUserDTO, @RequestParam(required = false) String error,
                         @RequestParam(value = "profileImage", required = false) MultipartFile profileImage) {
    try {
      userService.registerUser(registerUserDTO, profileImage, uploadPath);
      return "redirect:/user/login";
    } catch (IllegalArgumentException | IOException e) {
      return "redirect:/user/register?registerError=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
    }
  }

  @GetMapping("/logout")
  public String logout() {
    return "user/logout";
  }
}
