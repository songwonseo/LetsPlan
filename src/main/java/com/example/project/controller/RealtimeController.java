package com.example.project.controller;

import com.example.project.dto.*;
import com.example.project.repository.UserRepository;
import com.example.project.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class RealtimeController {

  @GetMapping("/chat")
  public String chatPage(
      HttpSession session,
      @SessionAttribute(name = "loginUser", required = false) ResponseUserDTO loginUser,
      Model model
  ) {
    if (loginUser == null) return "redirect:/user/login";

    model.addAttribute("userId", loginUser.getUid());
    model.addAttribute("username", loginUser.getName());
    return "chat";
  }

  @Autowired
  private UserRepository userRepository;

  @MessageMapping("/chat.send")
  @SendTo("/topic/chatroom")
  public Map<String,Object> sendChat(ChatDTO message, ResponseUserDTO responseUserDTO) {
    Map<String,Object> userMsg = new HashMap<>();
    Long myId = 0l; //0은 클라이언트 아이디가 없는, 시스템 알림
    if(message.getSenderId()!=null) myId = message.getSenderId();
    userMsg.put("uid",myId);
    userMsg.put("userMsg",message);
    if(myId!=0l)
//    System.out.println("유저 사진"+ userRepository.findById((long) myId).get().getProfileImg());
    userMsg.put("userProfile", userRepository.findById((long) myId).get().getProfileImg());
    return userMsg;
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
