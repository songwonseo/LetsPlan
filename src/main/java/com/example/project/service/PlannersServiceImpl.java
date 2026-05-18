package com.example.project.service;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.PageResultDTO;
import com.example.project.dto.ResponsePlannersDTO;
import com.example.project.entity.Planners;
import com.example.project.repository.PlannersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
@Log4j2
@RequiredArgsConstructor
public class PlannersServiceImpl implements PlannersService {

  private final PlannersRepository plannersRepository;

  @Override
  public PageResultDTO<ResponsePlannersDTO, Planners> getPlannersList(PageRequestDTO pageRequestDTO) {
    // 동적 검색이 없을 경우
    Page<Planners> result = plannersRepository.findAll(
        pageRequestDTO.getPageable(Sort.by("tid").descending()));

    // 동적 검색이 있는 경우
    Page<Planners> page = plannersRepository.searchPage(
        pageRequestDTO.getKeyword(), pageRequestDTO.getLocation(), pageRequestDTO.getCategory(),
        pageRequestDTO.getPageable(Sort.by("tid").descending())
    );

    Function<Planners, ResponsePlannersDTO> fn = this::entityToDto;

    //return new PageResultDTO<>(result, fn); // 동적 검색 無
    return new PageResultDTO<>(page, fn);     // 동적 검색 有
  }
}
