package com.example.project.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.project.dto.ResponseUserDTO;
import com.example.project.entity.Friend;
import com.example.project.entity.FriendStatus;
import com.example.project.entity.Notification;
import com.example.project.entity.NotificationType;
import com.example.project.entity.User;
import com.example.project.repository.FriendRepository;
import com.example.project.repository.NotificationRepository;
import com.example.project.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

  private final FriendRepository friendRepository;
  private final UserRepository userRepository;
  private final NotificationRepository notificationRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserService userService;
  
  @Override
  public List<ResponseUserDTO> getFriendList(Long uid) {

    List<Friend> friends = friendRepository.findFriends(uid);

    if (friends.isEmpty()) {

    }
    List<User> users = friends.stream().map(f -> 
      f.getRequester().getUid().equals(uid) ? f.getReceiver() : f.getRequester()
    ).toList();

    return users.stream()
            .map(userService::entityToDto)
            .toList();
  }

  @Override
  public List<ResponseUserDTO> searchFriend(String keyword) {

    List<Friend> friends = friendRepository.findByNameContaining(keyword);

    List<User> users = friends.stream().map(f -> 
      f.getRequester().getName().contains(keyword) ? f.getReceiver() : f.getRequester()
    ).toList();

    return users.stream()
            .map(userService::entityToDto)
            .toList();
  }

  @Override
  public Long addFriend(Long requesterUid, Long receiverUid) {
    if (requesterUid.equals(receiverUid)) {
      return -1L;
    }
    Optional<User> requester = userRepository.findById(requesterUid);
    Optional<User> receiver = userRepository.findById(receiverUid);

    if (requester.isPresent() && receiver.isPresent()) {
      if (friendRepository.existsByRequesterAndReceiver(requester.get(), receiver.get())) {
        return -2L;
      }
      Friend friend = Friend.builder()
                        .requester(requester.get())
                        .receiver(receiver.get())
                        .status(FriendStatus.PENDING)
                        .build();
      friendRepository.save(friend);

      Notification notification = Notification.builder()
                                    .user(receiver.get())
                                    .title(requester.get().getName() + " 님으로부터 친구 요청이 왔습니다.")
                                    .type(NotificationType.ACTIVITY)
                                    .build();
      notificationRepository.save(notification);
      return 1L;
    }
    return 0L;
  }
}
