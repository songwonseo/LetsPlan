package com.example.project.service;

import com.example.project.repository.PlannersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
public class PlannersServiceImpl implements PlannersService {

  private final PlannersRepository plannersRepository;
}
