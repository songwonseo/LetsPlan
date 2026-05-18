package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Planners extends BasicEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long tid;

  // 운영자
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "owner_id", nullable = false)
  private User owner;

  // 이름
  @Column(nullable = false, length = 50)
  private String name;

  // 설명
  @Column(nullable = false, length = 255)
  private String description;

  // 인원 제한
  @Column(nullable = false)
  private int maxPopulation;

  // 현재 인원 수
  @Column(nullable = false)
  private int population;

  // 썸네일
  private String PlannersThumbnail;

  // 배너
  private String PlannersBanner;

  // 공개 여부
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PlannersStatus status;

  // 지역
  @Column(nullable = false, length = 50)
  private String location;

  // 카테고리
  @Column(nullable = false, length = 20)
  private String category;
}
