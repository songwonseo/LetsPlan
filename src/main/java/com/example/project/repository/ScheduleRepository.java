package com.example.project.repository;

import com.example.project.dto.PageRequestDTO;
import com.example.project.entity.PlannersUser;
import com.example.project.entity.Schedule;
import com.example.project.repository.search.SearchScheduleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long>, SearchScheduleRepository {
  // 그룹아이디로 스케쥴 찾기 쿼리
  @EntityGraph(attributePaths = {"planners"}, type = EntityGraph.EntityGraphType.LOAD)
  Page<Schedule> findByPlanners_Tid(Long tid, Pageable pageable);

  boolean existsByTitle(String title);
  boolean existsBySidAndCreator_Uid(Long sid, Long uid);

  // 해당 일정이 마감됐는지 여부 확인
  @Query("select count(s) > 0 from Schedule s where s.sid = :sid and s.scheduleStatus = 'CLOSED'")
  boolean isClosed(@Param("sid") Long sid);

  @Query("select s from Schedule s where DATE(s.startDate) = :targetDate and s.scheduleStatus = 'CLOSED'")
  List<Schedule> findSchedulesByDate(@Param("targetDate") LocalDate targetDate);
}
