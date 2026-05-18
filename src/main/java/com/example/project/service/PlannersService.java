package com.example.project.service;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.PageResultDTO;
import com.example.project.dto.ResponsePlannersDTO;
import com.example.project.entity.Planners;

public interface PlannersService {
  PageResultDTO<ResponsePlannersDTO, Planners> getPlannersList(PageRequestDTO pageRequestDTO);

  default ResponsePlannersDTO entityToDto(Planners planners) {
    ResponsePlannersDTO responsePlannersDTO = ResponsePlannersDTO.builder()
        .tid(planners.getTid())
        .name(planners.getName())
        .description(planners.getDescription())
        .maxPopulation(planners.getMaxPopulation())
        .population(planners.getPopulation())
        .status(planners.getStatus())
        .location(planners.getLocation())
        .category(planners.getCategory())
        .build();

    return responsePlannersDTO;
  }
}
