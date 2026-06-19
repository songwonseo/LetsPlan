package com.example.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.project.entity.ScheduleBlock;
import com.example.project.entity.ScheduleParticipant;

public interface ScheduleBlockRepository extends JpaRepository<ScheduleBlock, Long> {
  
}
