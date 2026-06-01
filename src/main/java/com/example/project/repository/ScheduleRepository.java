package com.example.project.repository;

import com.example.project.entity.Schedule;
import com.example.project.repository.search.SearchScheduleRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Long>, SearchScheduleRepository {

}
