package com.example.project.controller;

import com.example.project.dto.*;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

@Controller
public class RealtimeController {

  @GetMapping("/chat")
  public String chatPage(
      @SessionAttribute(name = "loginUser", required = false) ResponseUserDTO loginUser,
      Model model
  ) {
    if (loginUser == null) {
      return "redirect:/user/login";
    }

    model.addAttribute("userId", loginUser.getUid());
    model.addAttribute("username", loginUser.getName());
    return "chat";
  }

  @MessageMapping("/chat.send")
  @SendTo("/topic/chatroom")
  public ChatDTO sendChat(ChatDTO message) {
    return message;
  }

  @MessageMapping("/task.move")
  @SendTo("/topic/task")
  public TaskMoveDTO moveTask(TaskMoveDTO message) {
    return message;
  }

  @MessageMapping("/cursor.batch")
  @SendTo("/topic/cursor.batch")
  public List<CursorDTO> cursorBatch(@Payload CursorBatchDTO payload) {
    return payload.getCursors();
  }

  @MessageMapping("/task.drag.start")
  @SendTo("/topic/task.drag")
  public DragStateDTO dragStart(DragStateDTO message) {
    message.setType("START");
    return message;
  }

  @MessageMapping("/task.drag.move")
  @SendTo("/topic/task.drag.move")
  public DragMoveDTO dragMove(@Payload DragMoveDTO message) {
    return message;
  }

  @MessageMapping("/task.drag.end")
  @SendTo("/topic/task.drag")
  public DragStateDTO dragEnd(DragStateDTO message) {
    message.setType("END");
    return message;
  }
}
