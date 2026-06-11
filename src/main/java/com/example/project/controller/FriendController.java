package com.example.project.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.project.dto.ResponseUserDTO;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.FriendService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Controller
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/friends")
public class FriendController {

  private final FriendService friendService;

  @GetMapping("")
  public String friends(@AuthenticationPrincipal AuthUserDTO user, @RequestParam(value = "keyword", required = false) String keyword, Model model) {
    Long uid = user != null ? user.getUid() : null;

    List<ResponseUserDTO> friendList;

    if (keyword == null || keyword.isBlank()) {
      friendList = friendService.getFriendList(uid);
    } else {
      friendList = friendService.searchFriend(keyword);
    }

    model.addAttribute("friendList", friendList);
    model.addAttribute("keyword", keyword);

    return "user/friends";
  }

  // 친구 추가 요청
  @PostMapping("/add")
  @ResponseBody
  public ResponseEntity<?> addFriend(@AuthenticationPrincipal AuthUserDTO user, @RequestParam("receiver") Long receiver) {
    Long uid = user != null ? user.getUid() : null;

    Long result = friendService.addFriend(uid, receiver);
    if (result == 1L) {
      return new ResponseEntity<>(HttpStatus.OK);
    } else if (result == -1L) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } else if (result == -2L) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
  }
  
}
