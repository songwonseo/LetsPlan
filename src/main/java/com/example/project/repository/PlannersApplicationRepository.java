package com.example.project.repository;

import com.example.project.entity.PlannersApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlannersApplicationRepository extends JpaRepository<PlannersApplication, Long> {
  @Query("select pa from PlannersApplication pa where pa.planners.tid = :tid and pa.status = 'PENDING'")
  List<PlannersApplication> findByPlanners_Tid(@Param("tid") Long tid);
}
