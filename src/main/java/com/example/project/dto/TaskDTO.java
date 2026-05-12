package com.example.project.dto;

public class TaskDTO {
  private Long taskId;
  private String newStatus;

  public TaskDTO() {}

  public Long getTaskId() {
    return taskId;
  }

  public void setTaskId(Long taskId) {
    this.taskId = taskId;
  }

  public String getNewStatus() {
    return newStatus;
  }

  public void setNewStatus(String newStatus) {
    this.newStatus = newStatus;
  }
}
