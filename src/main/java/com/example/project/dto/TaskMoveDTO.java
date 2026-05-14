package com.example.project.dto;

public class TaskMoveDTO {
  private Long userId;
  private String username;
  private Long taskId;
  private String newStatus;
  private String content;

  public TaskMoveDTO() {}

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }

  public Long getTaskId() { return taskId; }
  public void setTaskId(Long taskId) { this.taskId = taskId; }

  public String getNewStatus() { return newStatus; }
  public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

  public String getContent() { return content; }
  public void setContent(String content) { this.content = content; }
}
