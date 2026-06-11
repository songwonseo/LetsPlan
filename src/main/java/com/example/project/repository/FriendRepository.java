package com.example.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import com.example.project.entity.User;

import com.example.project.entity.Friend;

public interface FriendRepository extends JpaRepository<Friend, Long> {
  // 이름으로 친구 검색
  @Query("select f from Friend f where f.requester.name = :keyword or f.receiver.name = :keyword")
  List<Friend> findByNameContaining(String keyword);

  // 유저 아이디로 친구 목록 조회
  @Query("select f from Friend f where f.status = 'ACCEPTED' and f.requester.uid = :uid or f.receiver.uid = :uid")
  List<Friend> findFriends(@Param("uid") Long uid);

  // 친구 요청을 이미 보냈는지 여부 확인
  boolean existsByRequesterAndReceiver(User requester, User receiver);
}
