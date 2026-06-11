package com.example.project.service;

import java.util.List;

import com.example.project.dto.ResponseUserDTO;

public interface FriendService {

  List<ResponseUserDTO> getFriendList(Long uid);
  
  List<ResponseUserDTO> searchFriend(String keyword);

  Long addFriend(Long requesterUid, Long receiverUid);
}
