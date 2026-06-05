package com.example.project.repository;

import com.example.project.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
  @EntityGraph(attributePaths = {"roleSet"}, type = EntityGraph.EntityGraphType.LOAD)
  Optional<User> findByEmail(String email);

  boolean existsByEmail(String email);

  boolean existsByName(String name);

  List<User> findByEmailContainingIgnoreCase(String email);
}
