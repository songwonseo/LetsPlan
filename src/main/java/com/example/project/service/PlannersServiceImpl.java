package com.example.project.service;

import com.example.project.dto.PageRequestDTO;
import com.example.project.dto.PageResultDTO;
import com.example.project.dto.RegisterPlannersDTO;
import com.example.project.dto.ResponsePlannersDTO;
import com.example.project.entity.Planners;
import com.example.project.entity.PlannersRole;
import com.example.project.entity.PlannersUser;
import com.example.project.entity.User;
import com.example.project.repository.FavoriteRepository;
import com.example.project.repository.PlannersRepository;
import com.example.project.repository.PlannersUserRepository;
import com.example.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

@Service
@Log4j2
@RequiredArgsConstructor
public class PlannersServiceImpl implements PlannersService {

  private final PlannersRepository plannersRepository;
  private final UserRepository userRepository;
  private final FavoriteRepository favoriteRepository;
  private final PlannersUserRepository plannersUserRepository;

  @Override
  public PageResultDTO<ResponsePlannersDTO, Planners> getPlannersList(PageRequestDTO pageRequestDTO, Long uid) {
    Page<Planners> page = plannersRepository.searchPage(
        pageRequestDTO.getKeyword(), pageRequestDTO.getLocation(), pageRequestDTO.getCategory(),
        pageRequestDTO.getPageable(getPlannersSort(pageRequestDTO.getSort()))
    );

    Function<Planners, ResponsePlannersDTO> fn = planners -> {
      ResponsePlannersDTO dto = entityToDto(planners);

      if (uid != null) {
        dto.setFavorite(favoriteRepository.existsByUidAndTid(uid, planners.getTid()));    // 해당 플래너즈의 찜하기 여부 확인
      }

      return dto;
    };

    return new PageResultDTO<>(page, fn);
  }

  private Sort getPlannersSort(String sort) {   // 정렬 옵션
    if ("name".equalsIgnoreCase(sort)) {
      return Sort.by(Sort.Order.asc("name"), Sort.Order.desc("tid"));
    }

    if ("popular".equalsIgnoreCase(sort)) {
      return Sort.by(Sort.Order.desc("monthlyJoinCount"), Sort.Order.desc("tid"));
    }

    return Sort.by(Sort.Order.desc("tid"));
  }

  @Override
  public Long createPlanners(RegisterPlannersDTO registerPlannersDTO, Long uid,
                             MultipartFile plannersThumbnail, MultipartFile plannersBanner,
                             String uploadPath) throws IOException {
    if (plannersRepository.existsByName(registerPlannersDTO.getName())) {
      throw new IllegalArgumentException("이미 사용 중인 이름입니다.");
    }

    validateImage(plannersThumbnail);
    validateImage(plannersBanner);

    registerPlannersDTO.setPlannersThumbnail("/img/thumbnail.png");
    registerPlannersDTO.setPlannersBanner("/img/banner.png");

    if (plannersThumbnail != null && !plannersThumbnail.isEmpty()) {
      registerPlannersDTO.setPlannersThumbnail(savePlannersImage(
          plannersThumbnail, uploadPath, "thumbnail", "/plannersThumbnail/"));
    }

    if (plannersBanner != null && !plannersBanner.isEmpty()) {
      registerPlannersDTO.setPlannersBanner(savePlannersImage(
          plannersBanner, uploadPath, "banner", "/plannersBanner/"));
    }

    Planners planners = dtoToEntity(registerPlannersDTO);
    Optional<User> user = userRepository.findById(uid);
    planners.setOwner(user.get());
    PlannersUser plannersUser = PlannersUser.builder()
        .user(user.get())
        .planners(planners)
        .role(PlannersRole.ADMIN)
        .build();

    plannersRepository.save(planners);
    plannersUserRepository.save(plannersUser);

    return planners.getTid();
  }

  private void validateImage(MultipartFile image) {
    if (image != null && !image.isEmpty() && !image.getContentType().startsWith("image")) {
      throw new IllegalArgumentException("이미지 형식이 올바르지 않습니다.");
    }
  }

  private String savePlannersImage(MultipartFile image, String uploadPath, String imageType, String webPrefix)
      throws IOException {
    String originalName = image.getOriginalFilename();
    String fileName = originalName == null ? "image" : originalName.substring(originalName.lastIndexOf("\\") + 1);
    String folderPath = makeFolder(uploadPath, imageType);
    String uuid = UUID.randomUUID().toString();
    String saveFileName = uuid + "_" + fileName;

    String saveName = uploadPath + File.separator + "planners" + File.separator + imageType
        + File.separator + folderPath + File.separator + saveFileName;
    Path savePath = Paths.get(saveName);
    image.transferTo(savePath);

    return webPrefix + folderPath.replace(File.separator, "/") + "/" + saveFileName;
  }

  private String makeFolder(String uploadPath, String imageType) {
    String str = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    String folderPath = str.replace("/", File.separator);
    File uploadPathFolder = new File(uploadPath + File.separator + "planners" + File.separator + imageType, folderPath);

    if (!uploadPathFolder.exists()) {
      uploadPathFolder.mkdirs();
    }

    return folderPath;
  }

  @Override
  public List<ResponsePlannersDTO> getPopularPlanners(Long uid) {
    List<Planners> result = plannersRepository.findPopularPlanners();
    List<ResponsePlannersDTO> dto = result.stream().map(this::entityToDto).toList();
    dto.forEach(responsePlannersDTO -> {
      responsePlannersDTO.setFavorite(favoriteRepository.existsByUidAndTid(uid, responsePlannersDTO.getTid()));
    });
    return dto;
  }

  @Override
  public List<ResponsePlannersDTO> getRecommendedPlanners(Long uid) {
    List<Planners> result = plannersRepository.findRecommendedPlanners(uid);
    List<ResponsePlannersDTO> dto = result.stream().map(this::entityToDto).toList();
    dto.forEach(responsePlannersDTO -> {
      responsePlannersDTO.setFavorite(favoriteRepository.existsByUidAndTid(uid, responsePlannersDTO.getTid()));
    });
    System.out.println(uid);
    System.out.println(dto);
    return dto;
  }

  public ResponsePlannersDTO getPlannersById(Long tid) {
    Optional<Planners> result = plannersRepository.findById(tid);
    if (result.isPresent()) return entityToDto(result.get());

    return null;
  }

  public Map<String, List<Object>> getPlannersUserByTid(Long tid) {
    List<PlannersUser> result = plannersUserRepository.findByPlanners_Tid(tid);
    // result.get(0).getMid();
    User o = result.get(0).getPlanners().getOwner();
    Map<String, List<Object>> members = new HashMap<>();
    //방장 추출
    members.put("owner", Arrays.asList(o.getUid(), o.getName(), o.getProfileImg()));
    //멤버 추출
    List<Object> notowner = new ArrayList<>();
    result.forEach(m -> {
      if (o.getUid() != m.getUser().getUid()) {
        Object[] arr = {m.getUser().getUid(), m.getUser().getName(), m.getUser().getProfileImg()};
        notowner.add(arr);
      }
    });
    members.put("members", notowner);

    if (!result.isEmpty()) return members;
    return null;
  }
}
