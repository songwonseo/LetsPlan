package com.example.project.repository;

import com.example.project.entity.PlannersUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlannersUserRepository extends JpaRepository<PlannersUser, Long> {
  ////멤버 찾기 쿼리
  List<PlannersUser> findByPlanners_Tid(Long tid);
}
