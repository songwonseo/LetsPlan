package com.example.project.controller;

import com.example.project.entity.Notification;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttribute {

  private final NotificationService notificationService;

  @ModelAttribute
  public void addGlobalAttributes(Model model, @AuthenticationPrincipal AuthUserDTO user) {
    Long uid = user != null? user.getUid() : null;

    if (user != null) {
      List<Notification> notifications = notificationService.getNotifications(uid);
      int unreadCount = notificationService.getUnreadNotificationsCount(uid);

      model.addAttribute("notifications", notifications);
      model.addAttribute("unreadNotificationsCount", unreadCount);
    }
  }
}