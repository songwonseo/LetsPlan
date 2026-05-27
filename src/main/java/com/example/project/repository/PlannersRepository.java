package com.example.project.repository;

import com.example.project.entity.Planners;
import com.example.project.repository.search.SearchPlannersRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlannersRepository extends JpaRepository<Planners, Long>, SearchPlannersRepository {
  boolean existsByName(String name);

}
