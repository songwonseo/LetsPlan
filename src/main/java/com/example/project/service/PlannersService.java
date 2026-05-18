package com.example.project.service;

import com.example.project.dto.*;
import com.example.project.entity.Planners;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface PlannersService {
  PageResultDTO<ResponsePlannersDTO, Planners> getPlannersList(PageRequestDTO pageRequestDTO);

  Long createPlanners(RegisterPlannersDTO registerPlannersDTO, ResponseUserDTO owner,
                      MultipartFile plannersThumbnail, MultipartFile plannersBanner,
                      String uploadPath) throws IOException;

  default ResponsePlannersDTO entityToDto(Planners planners) {
    ResponsePlannersDTO responsePlannersDTO = ResponsePlannersDTO.builder()
        .tid(planners.getTid())
        .name(planners.getName())
        .description(planners.getDescription())
        .maxPopulation(planners.getMaxPopulation())
        .population(planners.getPopulation())
        .PlannersThumbnail(planners.getPlannersThumbnail())
        .PlannersBanner(planners.getPlannersBanner())
        .status(planners.getStatus())
        .location(planners.getLocation())
        .category(planners.getCategory())
        .build();

    return responsePlannersDTO;
  }

  default Planners dtoToEntity(RegisterPlannersDTO registerPlannersDTO) {
    Planners planners = Planners.builder()
        .name(registerPlannersDTO.getName())
        .description(registerPlannersDTO.getDescription())
        .maxPopulation(registerPlannersDTO.getMaxPopulation())
        .population(1)
        .PlannersThumbnail(registerPlannersDTO.getPlannersThumbnail())
        .PlannersBanner(registerPlannersDTO.getPlannersBanner())
        .location(registerPlannersDTO.getLocation())
        .category(registerPlannersDTO.getCategory())
        .status(registerPlannersDTO.getStatus())
        .build();
    return planners;
  }
}
