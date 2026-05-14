package com.example.project.controller;

import com.example.project.dto.LoginDTO;
import com.example.project.dto.RegisterUserDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

  private final UserService userService;

  @GetMapping("/login")
  public String login(@RequestParam(value = "redirect", required = false) String redirect, Model model) {
    if (redirect != null && !redirect.isBlank()) {
      model.addAttribute("redirect", redirect);
    }
    return "user/login";
  }

  @PostMapping("/login")
  public String login(LoginDTO loginDTO, HttpSession session, RedirectAttributes redirectAttributes,
                      @RequestParam(value = "redirect", required = false) String redirect) {
    ResponseUserDTO loginUser = userService.login(loginDTO);

    if (loginUser == null) {
      redirectAttributes.addFlashAttribute("error", "이메일 또는 비밀번호를 확인해주세요.");
      String redirectQuery = redirect != null ? "?redirect=" + URLEncoder.encode(redirect, StandardCharsets.UTF_8) : "";
      return "redirect:/user/login" + redirectQuery;
    }

    session.setAttribute("loginUser", loginUser);
    return "redirect:" + determineTargetUrl(redirect);
  }

  private String determineTargetUrl(String redirect) {
    if (redirect == null || redirect.isBlank()) {
      return "/index";
    }
    if (!redirect.startsWith("/") || redirect.startsWith("//")) {
      return "/index";
    }
    if (redirect.startsWith("/user/login") || redirect.startsWith("/user/register") || redirect.startsWith("/user/logout")) {
      return "/index";
    }
    return redirect;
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
