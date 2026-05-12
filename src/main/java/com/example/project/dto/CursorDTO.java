package com.example.project.dto;

public class CursorDTO {
  private Long userId;
  private String username;
  private int x;
  private int y;

  public CursorDTO() {}

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }

  public int getX() { return x; }
  public void setX(int x) { this.x = x; }

  public int getY() { return y; }
  public void setY(int y) { this.y = y; }
}