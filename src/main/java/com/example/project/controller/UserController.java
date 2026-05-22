package com.example.project.controller;

import com.example.project.dto.LoginDTO;
import com.example.project.dto.RegisterUserDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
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
@RequestMapping("/user")
public class UserController {

  @Value("${com.example.upload.path}")
  private String uploadPath;

  private final UserService userService;

  @GetMapping("/login")
  public String login() {
    return "user/login";
  }

  @PostMapping("/login")
  public String login(LoginDTO loginDTO, HttpSession session) {
    ResponseUserDTO loginUser = userService.login(loginDTO);

    if (loginUser == null) {
      return "redirect:/user/login?loginError=true";
    }

    session.setAttribute("loginUser", loginUser);
    return "redirect:/";
  }

  @GetMapping("/register")
  public String register() {
    return "user/register";
  }

  @PostMapping("/register")
  public String register(RegisterUserDTO registerUserDTO,
                         @RequestParam(value = "profileImage", required = false) MultipartFile profileImage) {
    try {
      userService.registerUser(registerUserDTO, profileImage, uploadPath);
      return "redirect:/user/login";
    } catch (IllegalArgumentException | IOException e) {
      return "redirect:/user/register?registerError=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
    }
  }

  @GetMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return "redirect:/user/login";
  }

  @GetMapping("/test")
  public String test() {
    return "/test";
  }
}
