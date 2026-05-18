package com.example.project.dto;

public class ChatDTO{
  private String sender, content;
  private Long senderId;

  public ChatDTO() {}

  public ChatDTO(String sender, String content, Long senderId) {
    this.sender = sender;
    this.content = content;
    this.senderId = senderId;
  }

  public String getSender() { return sender; }

  public void setSender(String sender) {
    this.sender = sender;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) { this.content = content; }

  public Long getSenderId() {
    return senderId;
  }

  public void setSenderId(Long senderId) {
    this.senderId = senderId;
  }

}