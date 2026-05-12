package com.example.project.service;

import com.example.project.dto.RegisterUserDTO;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

  private UserRepository userRepository;

  public Long registerUser(RegisterUserDTO registerUserDTO) {
    User user = userRepository.save(dtoToEntity(registerUserDTO));

    return user.getUid();
  }
}
