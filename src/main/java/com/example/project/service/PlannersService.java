package com.example.project.service;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.PageResultDTO;
import com.example.project.dto.RegisterPlannersDTO;
import com.example.project.dto.ResponsePlannersDTO;
import com.example.project.entity.Planners;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface PlannersService {
  PageResultDTO<ResponsePlannersDTO, Planners> getPlannersList(PageRequestDTO pageRequestDTO, Long uid);

  Long createPlanners(RegisterPlannersDTO registerPlannersDTO, Long uid,
                      MultipartFile plannersThumbnail, MultipartFile plannersBanner,
                      String uploadPath) throws IOException;

  List<ResponsePlannersDTO> getPopularPlanners(Long uid);

  List<ResponsePlannersDTO> getRecommendedPlanners(Long uid);

  ResponsePlannersDTO getPlannersById(Long tid);

  Map<String, List<Object>> getPlannersUserByTid(Long tid);

  default ResponsePlannersDTO entityToDto(Planners planners) {
    ResponsePlannersDTO responsePlannersDTO = ResponsePlannersDTO.builder()
        .tid(planners.getTid())
        .name(planners.getName())
        .description(planners.getDescription())
        .adminEmail(planners.getOwner().getEmail())
        .maxPopulation(planners.getMaxPopulation())
        .population(planners.getPopulation())
        .plannersThumbnail(planners.getPlannersThumbnail())
        .plannersBanner(planners.getPlannersBanner())
        .status(planners.getStatus())
        .location(planners.getLocation())
        .category(planners.getCategory())
        .regDate(planners.getRegDate())
        .modDate(planners.getModDate())
        .build();

    return responsePlannersDTO;
  }

  default Planners dtoToEntity(RegisterPlannersDTO registerPlannersDTO) {
    Planners planners = Planners.builder()
        .name(registerPlannersDTO.getName())
        .description(registerPlannersDTO.getDescription())
        .maxPopulation(registerPlannersDTO.getMaxPopulation())
        .population(1)
        .plannersThumbnail(registerPlannersDTO.getPlannersThumbnail())
        .plannersBanner(registerPlannersDTO.getPlannersBanner())
        .location(registerPlannersDTO.getLocation())
        .category(registerPlannersDTO.getCategory())
        .status(registerPlannersDTO.getStatus())
        .build();
    return planners;
  }
}
