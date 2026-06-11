package com.example.project.repository;

import com.example.project.entity.PlannersApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlannersApplicationRepository extends JpaRepository<PlannersApplication, Long> {
  List<PlannersApplication> findByPlanners_Tid(Long tid);
}
