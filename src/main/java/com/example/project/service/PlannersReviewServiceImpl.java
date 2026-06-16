package com.example.project.service;

import com.example.project.entity.Planners;
import com.example.project.entity.PlannersReview;
import com.example.project.entity.User;
import com.example.project.repository.PlannersRepository;
import com.example.project.repository.PlannersReviewRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlannersReviewServiceImpl implements PlannersReviewService {

  private final PlannersReviewRepository plannersReviewRepository;
  private final PlannersRepository plannersRepository;
  private final UserRepository userRepository;

@Override
public void createReview(Long tid, Long uid, String title, Integer rating, String content){
  Planners planners = plannersRepository.findById(tid)
  .orElseThrow(() -> new IllegalArgumentException("플래너즈를 찾을 수 없습니다."));

  User user = userRepository.findById(uid)
  .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

  PlannersReview review = PlannersReview.builder()
    .planners(planners)
    .user(user)
    .title(title)
    .rating(rating)
    .content(content)
    .build();

  plannersReviewRepository.save(review);
}

@Override
public List<PlannersReview> getReviewList(Long tid) {
	return plannersReviewRepository.findByPlanners_TidOrderByRegDateDesc(tid);
}
}