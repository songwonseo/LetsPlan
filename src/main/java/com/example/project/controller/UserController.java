package com.example.project.controller;

import com.example.project.dto.LoginDTO;
import com.example.project.dto.RegisterUserDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

  private final UserService userService;

  @GetMapping("/login")
  public String login() {
    return "user/login";
  }

  @PostMapping("/login")
  public String login(LoginDTO loginDTO, HttpSession session, RedirectAttributes redirectAttributes) {
    ResponseUserDTO loginUser = userService.login(loginDTO);

    if (loginUser == null) {
      redirectAttributes.addFlashAttribute("error", "이메일 또는 비밀번호를 확인해주세요.");
      return "redirect:/user/login";
    }

    session.setAttribute("loginUser", loginUser);
    return "redirect:/chat";
  }

  @GetMapping("/register")
  public String register() {
    return "user/register";
  }

  @PostMapping("/register")
  public String register(RegisterUserDTO registerUserDTO, RedirectAttributes redirectAttributes) {
    try {
      userService.registerUser(registerUserDTO);
      redirectAttributes.addFlashAttribute("message", "회원가입이 완료되었습니다. 로그인해주세요.");
      return "redirect:/user/login";
    } catch (IllegalArgumentException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
      return "redirect:/user/register";
    }
  }

  @PostMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return "redirect:/user/login";
  }
}
