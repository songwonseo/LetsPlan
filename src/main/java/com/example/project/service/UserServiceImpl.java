package com.example.project.service;

import com.example.project.dto.LoginDTO;
import com.example.project.dto.RegisterUserDTO;
import com.example.project.dto.ResponseUserDTO;
import com.example.project.entity.User;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public Long registerUser(RegisterUserDTO registerUserDTO, MultipartFile profileImage) throws IOException {
    if (userRepository.existsByEmail(registerUserDTO.getEmail())) {
      throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
    }

    if (userRepository.existsByName(registerUserDTO.getName())) {
      throw new IllegalArgumentException("이미 사용 중인 이름입니다.");
    }

    String profileImagePath = "/img/default-profile.png";

    if (profileImage != null && !profileImage.isEmpty()) {
      String originalFilename = profileImage.getOriginalFilename();
      String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
      String fileName = UUID.randomUUID() + ext;

      Path uploadPath = Paths.get("uploads/profile");
      Files.createDirectories(uploadPath);

      Path filePath = uploadPath.resolve(fileName);
      Files.copy(profileImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

      profileImagePath = "/profile/" + fileName;
    }

    registerUserDTO.setPassword(passwordEncoder.encode(registerUserDTO.getPassword()));
    registerUserDTO.setProfileImg(profileImagePath);
    User user = userRepository.save(dtoToEntity(registerUserDTO));

    return user.getUid();
  }

  public ResponseUserDTO login(LoginDTO loginDTO) {
    Optional<User> user = userRepository.findByEmail(loginDTO.getEmail());

    return user
        .filter(value -> passwordEncoder.matches(loginDTO.getPassword(), value.getPassword()))
        .map(this::entityToDto)
        .orElse(null);
  }
}
