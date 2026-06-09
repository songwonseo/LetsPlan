package com.example.project.service;

import com.example.project.entity.Notification;
import com.example.project.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

  private final NotificationRepository notificationRepository;

  @Override
  public List<Notification> getNotifications(Long uid) {
    return notificationRepository.findNotificationsByUserId(uid);
  }

  @Override
  public int getNotificationsCount(Long uid) {
    return notificationRepository.findNotificationsCount(uid);
  }

  @Override
  public void removeNotification(Long nid) {
    notificationRepository.deleteById(nid);
  }
}
