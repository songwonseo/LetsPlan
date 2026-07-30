package com.example.project.config;

import com.example.project.entity.*;
import com.example.project.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataInitializer implements ApplicationRunner {

  private static final String DEMO_EMAIL = "demo@letsplan.kr";

  private final UserRepository userRepository;
  private final PlannersRepository plannersRepository;
  private final PlannersUserRepository plannersUserRepository;
  private final FriendRepository friendRepository;
  private final NotificationRepository notificationRepository;
  private final PlannersReviewRepository reviewRepository;
  private final GuestbookRepository guestbookRepository;
  private final FavoriteRepository favoriteRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${app.demo.password:Demo1234!}")
  private String demoPassword;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    // 재배포나 재시작 때 같은 데이터가 중복 생성되지 않도록 한다.
    if (userRepository.existsByEmail(DEMO_EMAIL)) {
      refreshDemoImages();
      return;
    }

    String encodedPassword = passwordEncoder.encode(demoPassword);

    User demo = saveUser(DEMO_EMAIL, "여행하는민준", encodedPassword,
        "서울", "여행", "/img/demo/profiles/minjun.png");
    User sora = saveUser("sora@letsplan.kr", "주말의소라", encodedPassword,
        "서울", "맛집", "/img/demo/profiles/sora.png");
    User yujin = saveUser("yujin@letsplan.kr", "전시보는유진", encodedPassword,
        "경기", "전시", "/img/demo/profiles/yujin.png");
    User jiho = saveUser("jiho@letsplan.kr", "러닝하는지호", encodedPassword,
        "서울", "운동", "/img/demo/profiles/jiho.png");
    User haneul = saveUser("haneul@letsplan.kr", "사진찍는하늘", encodedPassword,
        "인천", "사진", "/img/demo/profiles/haneul.png");
    User eunchae = saveUser("eunchae@letsplan.kr", "책읽는은채", encodedPassword,
        "서울", "독서", "/img/demo/profiles/eunchae.png");

    Planners jeju = savePlanner(demo,
        "가을 제주, 천천히 한 바퀴",
        "렌터카로 숨은 해변과 오름을 둘러보는 3박 4일 여행입니다. 사진도 찍고 맛있는 것도 먹어요.",
        "제주", "여행", 8, 5, "/img/demo/planners/jeju.png");
    Planners seongsu = savePlanner(sora,
        "토요일 성수 맛집 산책",
        "웨이팅이 길지 않은 브런치 가게부터 조용한 카페까지 함께 걸어요. 첫 참여도 환영합니다.",
        "서울", "맛집", 6, 4, "/img/demo/planners/seongsu.png");
    Planners running = savePlanner(jiho,
        "한강 5km 초보 러닝",
        "여의나루역에서 만나 대화 가능한 속도로 달립니다. 기록보다 꾸준함이 목표예요.",
        "서울", "운동", 10, 4, "/img/demo/planners/running.png");
    Planners exhibition = savePlanner(yujin,
        "이번 달 전시 같이 보기",
        "전시를 보고 근처 카페에서 각자 좋았던 작품을 이야기해요. 미술 지식은 없어도 괜찮습니다.",
        "서울", "전시", 7, 3, "/img/demo/planners/exhibition.png");

    addMembers(jeju, demo, List.of(sora, yujin, haneul, eunchae));
    addMembers(seongsu, sora, List.of(demo, eunchae, haneul));
    addMembers(running, jiho, List.of(demo, sora, eunchae));
    addMembers(exhibition, yujin, List.of(demo, haneul));

    friendRepository.saveAll(List.of(
        friendship(demo, sora, FriendStatus.ACCEPTED),
        friendship(demo, yujin, FriendStatus.ACCEPTED),
        friendship(jiho, demo, FriendStatus.ACCEPTED),
        friendship(haneul, demo, FriendStatus.PENDING),
        friendship(eunchae, demo, FriendStatus.PENDING)
    ));

    favoriteRepository.saveAll(List.of(
        favorite(demo, seongsu),
        favorite(demo, exhibition),
        favorite(sora, jeju),
        favorite(yujin, jeju),
        favorite(haneul, seongsu)
    ));

    reviewRepository.saveAll(List.of(
        review(jeju, sora, "준비 과정부터 든든했어요", 5,
            "동선과 준비물이 깔끔하게 공유돼서 처음 만난 분들과도 편하게 여행했습니다."),
        review(jeju, haneul, "사진 찍기 좋은 코스", 5,
            "유명한 곳만 도는 일정이 아니라 여유로웠고, 해 질 무렵 해변이 특히 좋았어요."),
        review(seongsu, demo, "혼자 갔어도 어색하지 않았어요", 4,
            "진행자가 자연스럽게 대화를 이끌어 줬고 가게 선정도 좋았습니다."),
        review(running, eunchae, "정말 초보자 친화적이에요", 5,
            "중간중간 속도를 맞춰 주셔서 끝까지 즐겁게 달릴 수 있었습니다.")
    ));

    guestbookRepository.saveAll(List.of(
        guestbook(jeju, yujin, "다음 여행 일정도 열리면 꼭 알려주세요!"),
        guestbook(jeju, haneul, "우도 대신 비자림 코스를 넣어도 좋을 것 같아요."),
        guestbook(seongsu, eunchae, "채식 메뉴가 있는 가게도 포함되는지 궁금해요."),
        guestbook(running, sora, "러닝화만 있으면 참여 가능한가요?"),
        guestbook(exhibition, demo, "관람 후 이야기 나누는 시간이 기대됩니다.")
    ));

    Notification friendAccepted = notification(demo,
        "주말의소라님과 친구가 되었습니다.", NotificationType.ACTIVITY,
        "/friends");
    friendAccepted.markAsRead();

    notificationRepository.saveAll(List.of(
        friendAccepted,
        notification(demo, "사진찍는하늘님이 친구 요청을 보냈습니다.",
            NotificationType.ACTIVITY, "/friends"),
        notification(demo, "'토요일 성수 맛집 산책' 일정이 업데이트되었습니다.",
            NotificationType.SCHEDULE, "/planners/detail?tid=" + seongsu.getTid()),
        notification(demo, "'이번 달 전시 같이 보기'에 새로운 방명록이 등록되었습니다.",
            NotificationType.GROUP, "/planners/member?tid=" + exhibition.getTid()),
        notification(sora, "여행하는민준님이 플래너에 참여했습니다.",
            NotificationType.GROUP, "/planners/detail?tid=" + seongsu.getTid()),
        notification(yujin, "'가을 제주, 천천히 한 바퀴' 후기가 등록되었습니다.",
            NotificationType.GROUP, "/planners/review?tid=" + jeju.getTid())
    ));
  }

  private User saveUser(String email, String name, String password,
                        String location, String category, String profileImg) {
    User user = User.builder()
        .email(email)
        .password(password)
        .name(name)
        .location(location)
        .category(category)
        .profileImg(profileImg)
        .status(UserStatus.ACTIVE)
        .build();
    user.addMemberRole(UserRole.USER);
    return userRepository.save(user);
  }

  private void refreshDemoImages() {
    updateProfileImage(DEMO_EMAIL, "/img/demo/profiles/minjun.png");
    updateProfileImage("sora@letsplan.kr", "/img/demo/profiles/sora.png");
    updateProfileImage("yujin@letsplan.kr", "/img/demo/profiles/yujin.png");
    updateProfileImage("jiho@letsplan.kr", "/img/demo/profiles/jiho.png");
    updateProfileImage("haneul@letsplan.kr", "/img/demo/profiles/haneul.png");
    updateProfileImage("eunchae@letsplan.kr", "/img/demo/profiles/eunchae.png");

    updatePlannerImage("가을 제주, 천천히 한 바퀴", "/img/demo/planners/jeju.png");
    updatePlannerImage("토요일 성수 맛집 산책", "/img/demo/planners/seongsu.png");
    updatePlannerImage("한강 5km 초보 러닝", "/img/demo/planners/running.png");
    updatePlannerImage("이번 달 전시 같이 보기", "/img/demo/planners/exhibition.png");
  }

  private void updateProfileImage(String email, String imagePath) {
    userRepository.findByEmail(email)
        .ifPresent(user -> user.changeProfileImg(imagePath));
  }

  private void updatePlannerImage(String name, String imagePath) {
    plannersRepository.findAll().stream()
        .filter(planners -> planners.getName().equals(name))
        .findFirst()
        .ifPresent(planners -> {
          planners.changeThumbnail(imagePath);
          planners.changeBanner(imagePath);
        });
  }

  private Planners savePlanner(User owner, String name, String description,
                               String location, String category,
                               int maxPopulation, int population, String imagePath) {
    return plannersRepository.save(Planners.builder()
        .owner(owner)
        .name(name)
        .description(description)
        .location(location)
        .category(category)
        .maxPopulation(maxPopulation)
        .population(population)
        .plannersThumbnail(imagePath)
        .plannersBanner(imagePath)
        .status(PlannersStatus.PUBLIC)
        .build());
  }

  private void addMembers(Planners planners, User owner, List<User> members) {
    plannersUserRepository.save(PlannersUser.builder()
        .planners(planners)
        .user(owner)
        .role(PlannersRole.ADMIN)
        .build());

    plannersUserRepository.saveAll(members.stream()
        .map(user -> PlannersUser.builder()
            .planners(planners)
            .user(user)
            .role(PlannersRole.USER)
            .build())
        .toList());
  }

  private Friend friendship(User requester, User receiver, FriendStatus status) {
    return Friend.builder()
        .requester(requester)
        .receiver(receiver)
        .status(status)
        .build();
  }

  private Favorite favorite(User user, Planners planners) {
    return Favorite.builder().user(user).planners(planners).build();
  }

  private PlannersReview review(Planners planners, User user, String title,
                                int rating, String content) {
    return PlannersReview.builder()
        .planners(planners)
        .user(user)
        .title(title)
        .rating(rating)
        .content(content)
        .build();
  }

  private Guestbook guestbook(Planners planners, User writer, String content) {
    return Guestbook.builder()
        .planners(planners)
        .writer(writer)
        .content(content)
        .build();
  }

  private Notification notification(User user, String title,
                                    NotificationType type, String url) {
    return Notification.builder()
        .user(user)
        .title(title)
        .type(type)
        .url(url)
        .build();
  }
}
