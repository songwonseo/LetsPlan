package com.example.project.repository;

import com.example.project.entity.PlannersUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlannersUserRepository extends JpaRepository<PlannersUser, Long> {
  ////멤버 찾기 쿼리
  List<PlannersUser> findByPlanners_Tid(Long tid);

  // 초대받은 사용자가 이미 플래너즈에 가입되어 있는지 확인
  boolean existsByPlanners_TidAndUser_Uid(Long tid, Long uid);
}
