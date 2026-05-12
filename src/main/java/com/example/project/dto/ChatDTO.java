package com.example.project.dto;

public class ChatDTO {
  private String sender;
  private String content;

  public ChatDTO() {}

  public ChatDTO(String sender, String content) {
    this.sender = sender;
    this.content = content;
  }

  public String getSender() {
    return sender;
  }

  public void setSender(String sender) {
    this.sender = sender;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }
}