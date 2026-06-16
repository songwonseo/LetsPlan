package com.example.project.service;

import java.util.List;

import com.example.project.entity.PlannersReview;

public interface PlannersReviewService {

  void createReview(Long tid, Long uid, String title, Integer rating, String content);

  List<PlannersReview> getReviewList(Long tid);
}