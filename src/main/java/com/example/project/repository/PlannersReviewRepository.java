package com.example.project.repository;

import com.example.project.entity.PlannersReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlannersReviewRepository extends JpaRepository<PlannersReview, Long> {
  
  List<PlannersReview> findByPlanners_TidOrderByRegDateDesc(Long tid);  

}
