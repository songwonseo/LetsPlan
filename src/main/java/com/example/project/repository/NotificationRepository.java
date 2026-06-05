package com.example.project.repository;

import com.example.project.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
  @Query("select n from Notification n where user.uid = :uid")
  List<Notification> findNotificationsByUserId(@Param("uid") Long uid);

  @Query("select count(n) from Notification n where user.uid = :uid and n.isRead = false")
  int findUnreadNotificationsCount(@Param("uid") Long uid);
}
