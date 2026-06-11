package com.example.project.controller;

import com.example.project.dto.ApplicationDTO;
import com.example.project.entity.*;
import com.example.project.repository.PlannersApplicationRepository;
import com.example.project.repository.PlannersRepository;
import com.example.project.repository.PlannersUserRepository;
import com.example.project.repository.UserRepository;
import com.example.project.security.dto.AuthUserDTO;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/planners/join")
@RequiredArgsConstructor
public class ApplicationController {

  private final PlannersRepository plannersRepository;
  private final PlannersApplicationRepository applicationRepository;
  private final PlannersUserRepository plannersUserRepository;
  private final UserRepository userRepository;
  private final ObjectMapper objectMapper;

  // 가입 양식 불러오기
  @GetMapping("/{tid}/form")
  public ResponseEntity<?> getForm(@PathVariable("tid") Long tid) {
    Planners planners = plannersRepository.findById(tid).orElseThrow();
    String jsonSchema = planners.getFormSchema();
    if(jsonSchema == null || jsonSchema.isEmpty()) {
      return ResponseEntity.ok("[]");
    }
    return ResponseEntity.ok(jsonSchema);
  }

  // 가입 양식 저장
  @PostMapping("/{tid}/form")
  public ResponseEntity<?> saveForm(@PathVariable("tid") Long tid, @RequestBody ApplicationDTO.FormSaveRequest request) throws Exception {
    Planners planners = plannersRepository.findById(tid).orElseThrow();

    String jsonSchema = objectMapper.writeValueAsString(request.getFormSchema());
    planners.changeFormSchema(jsonSchema);
    plannersRepository.save(planners);

    return ResponseEntity.ok().build();
  }

  // 가입 신청
  @PostMapping("/{tid}/apply")
  public ResponseEntity<?> submitApplication(@PathVariable("tid") Long tid, @RequestBody ApplicationDTO.SubmitRequest request, 
                                             @AuthenticationPrincipal AuthUserDTO authUser) throws Exception {

    String jsonAnswers = objectMapper.writeValueAsString(request.getAnswers());
    Planners planners = plannersRepository.findById(tid).orElseThrow();
    User user = userRepository.findById(authUser.getUid()).orElseThrow();

    PlannersApplication application = new PlannersApplication();
    application.setPlanners(planners);
    application.setUser(user);
    application.setAnswersJson(jsonAnswers);
    application.setStatus(ApplicationStatus.PENDING);

    applicationRepository.save(application);

    return ResponseEntity.ok().build();
  }

  // 가입 신청 목록 불러오기
  @GetMapping("/{tid}/applications")
  public ResponseEntity<List<ApplicationDTO.ApplicationResponse>> getApplications(@PathVariable("tid") Long tid) {
    List<PlannersApplication> applications = applicationRepository.findByPlanners_Tid(tid);
    List<ApplicationDTO.ApplicationResponse> responses = applications.stream().map(app -> {
      ApplicationDTO.ApplicationResponse res = new ApplicationDTO.ApplicationResponse();
      res.setId(app.getId());
      res.setUserName(app.getUser().getName());
      res.setUserEmail(app.getUser().getEmail());
      res.setStatus(app.getStatus().name());
      try {
        List<Map<String, String>> answers = objectMapper.readValue(app.getAnswersJson(), new TypeReference<List<Map<String, String>>>(){});
        res.setAnswers(answers);
      } catch (Exception e) {
        res.setAnswers(List.of());
      }
      return res;
    }).collect(Collectors.toList());

    return ResponseEntity.ok(responses);
  }

  // 가입 신청 승인
  @PostMapping("/applications/{applicationId}/approve")
  public ResponseEntity<?> approveApplication(@PathVariable("applicationId") Long applicationId) {
    PlannersApplication application = applicationRepository.findById(applicationId).orElseThrow();

    application.setStatus(ApplicationStatus.APPROVED);
    applicationRepository.save(application);

    Planners planners = application.getPlanners();
    User user = application.getUser();
    
    boolean exists = plannersUserRepository.existsByPlanners_TidAndUser_Uid(planners.getTid(), user.getUid());
    if(!exists) {
      PlannersUser plannersUser = PlannersUser.builder()
          .planners(planners)
          .user(user)
          .role(PlannersRole.USER)
          .build();
      plannersUserRepository.save(plannersUser);
      planners.increasePopulation();
      plannersRepository.save(planners);
    }

    return ResponseEntity.ok().build();
  }

  // 가입 신청 거부
  @PostMapping("/applications/{applicationId}/reject")
  public ResponseEntity<?> rejectApplication(@PathVariable("applicationId") Long applicationId) {
    PlannersApplication application = applicationRepository.findById(applicationId).orElseThrow();

    application.setStatus(ApplicationStatus.REJECTED);
    applicationRepository.save(application);

    return ResponseEntity.ok().build();
  }
}
