package com.example.project.repository;

import com.example.project.entity.Planners;
import com.example.project.entity.PlannersStatus;
import com.example.project.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PlannersRepositoryTests {
  @Autowired
  private PlannersRepository plannersRepository;

  @Test
  public void insertPlanners() {
    Planners planners = Planners.builder()
        .name("Test Planner")
        .description("Test Planner")
        .location("서울")
        .category("취미")
        .maxPopulation(20)
        .population(0)
        .owner(User.builder().uid(1L).build())
        .status(PlannersStatus.PUBLIC)
        .build();
    plannersRepository.save(planners);
  }
}