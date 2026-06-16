package com.example.project.controller;

import com.example.project.dto.*;
import com.example.project.repository.UserRepository;
import com.example.project.security.dto.AuthUserDTO;
import com.example.project.service.PlannersService;
import com.example.project.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import org.springframework.web.client.RestTemplate; // RestTemplate
import tools.jackson.core.type.TypeReference; // 제네릭 타입 참조
import tools.jackson.databind.ObjectMapper; // 핵심 Mapper

@Controller
public class RealtimeController {

  // private Map<String, String> weatherImg = Map.of();

  // 날짜함수
  public String parseDate(String input) {
    if (input == null || input.trim().isEmpty()) {
      return null; // 입력이 없으면 null
    }

    // 앞뒤 + 중간 공백 제거
    input = input.trim().replaceAll("\\s+", "");

    LocalDate today = LocalDate.now();
    LocalDate targetDate = null;

    // 오늘 / 내일
    if (input.equals("오늘")) {
      targetDate = today;
    } else if (input.equals("내일")) {
      targetDate = today.plusDays(1);
    }
    // 0월0일 패턴
    else if (input.matches("\\d{1,2}월\\d{1,2}일")) {
      Pattern p = Pattern.compile("(\\d{1,2})월(\\d{1,2})일");
      Matcher m = p.matcher(input);
      if (m.find()) {
        int month = Integer.parseInt(m.group(1));
        int day = Integer.parseInt(m.group(2));
        targetDate = LocalDate.of(today.getYear(), month, day);
      }
    }
    // 0.0 패턴 (월.일)
    else if (input.matches("\\d{1,2}\\.\\d{1,2}")) {
      String[] parts = input.split("\\.");
      int month = Integer.parseInt(parts[0]);
      int day = Integer.parseInt(parts[1]);
      targetDate = LocalDate.of(today.getYear(), month, day);
    }
    // 연도 포함 (예: 27년6월20일, 2027년6월20일)
    else if (input.matches("\\d{2,4}년\\d{1,2}월\\d{1,2}일")) {
      Pattern p = Pattern.compile("(\\d{2,4})년(\\d{1,2})월(\\d{1,2})일");
      Matcher m = p.matcher(input);
      if (m.find()) {
        int year = Integer.parseInt(m.group(1));
        if (year < 100) { // 2자리 연도 처리
          year += 2000;
        }
        int month = Integer.parseInt(m.group(2));
        int day = Integer.parseInt(m.group(3));
        targetDate = LocalDate.of(year, month, day);
      }
    }

    // 매칭된 게 없으면 null 반환
    if (targetDate == null) {
      return null;
    }

    // yyyyMMdd 포맷으로 반환
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    return targetDate.format(formatter);
  }

  private Map<String, Integer> stationMap = Map.ofEntries(
      Map.entry("서울", 108),
      Map.entry("인천", 112),
      Map.entry("수원", 119),
      Map.entry("춘천", 101),
      Map.entry("강릉", 105),
      Map.entry("청주", 131),
      Map.entry("대전", 133),
      Map.entry("전주", 146),
      Map.entry("광주", 156),
      Map.entry("목포", 165),
      Map.entry("대구", 143),
      Map.entry("포항", 138),
      Map.entry("울산", 152),
      Map.entry("부산", 159),
      Map.entry("제주", 184));

  private Map<String, String> weatherImg = Map.of(
      "맑음", "https://cdn.pixabay.com/photo/2026/01/27/17/27/hills-10091311_1280.png",
      "더움", "https://cdn.pixabay.com/photo/2017/02/16/17/47/icon-2071969_1280.png",
      "추움", "https://cdn.pixabay.com/photo/2013/07/13/10/10/cold-156666_1280.png",
      "흐림", "https://cdn.pixabay.com/photo/2013/04/01/09/22/clouds-98536_1280.png",
      "비옴", "https://cdn.pixabay.com/photo/2016/03/31/20/31/green-1295839_1280.png",
      "폭우", "https://cdn.pixabay.com/photo/2013/07/12/15/03/clouds-149344_1280.png",
      "눈내림", "https://cdn.pixabay.com/photo/2022/12/21/12/42/christmas-card-7669974_1280.png");

  // 날씨 그림으로 반환
  public String classifyWeather(String[] cols) {

    double wsAvg = parse(cols[2]); // WS_AVG
    double taAvg = parse(cols[10]); // 평균기온 (TA_AVG)
    double taMax = parse(cols[11]); // TA_MAX
    double taMin = parse(cols[13]); // TA_MIN
    double ssDay = parse(cols[32]); // SS_DAY
    double rnDay = parse(cols[38]); // RN_DAY
    double rn60mMax = parse(cols[41]); // RN_60M_MAX
    double sdNew = parse(cols[47]); // SD_NEW

    String wind;
    String weather;

    // 바람
    if (wsAvg >= 8) {
      wind = "강";
    } else if (wsAvg >= 4) {
      wind = "중";
    } else {
      wind = "약";
    }

    // 날씨
    if (sdNew > 0) {
      weather = "눈내림";
    } else if (rnDay > 0) {
      weather = rn60mMax >= 50 ? "폭우" : "비옴";
    } else if (ssDay >= 8) {
      weather = "맑음";
    } else if (ssDay >= 4) {
      weather = "흐림";
    } else {
      weather = "흐림";
    }

    // 온도 보정
    if (weather.equals("맑음") || weather.equals("흐림")) {
      if (taMax >= 30) {
        weather = "더움";
      } else if (taMin <= 0) {
        weather = "추움";
      }
    }

    return weather
        + "<img style=\"width:150px;\" src=\"" + weatherImg.get(weather) + "\">"
        + "<br>🌡️ 평균기온 : " + taAvg + "℃"
        + "<br>💦 강수량 : " + (rnDay > 0 ? rnDay + "mm" : "없음")
        + "<br>💨 바람 : " + wind + "이랄까..";
  }

  private double parse(String value) {
    try {
      double d = Double.parseDouble(value);

      // 기상청 결측치
      if (d == -9.0 || d == -99.0) {
        return 0;
      }

      return d;
    } catch (Exception e) {
      return 0;
    }
  }

  @GetMapping("/chat")
  public String chatPage(@AuthenticationPrincipal AuthUserDTO user, Model model) {

    model.addAttribute("username", user.getName());
    return "chat";
  }

  @Autowired
  private UserRepository userRepository;

  private Map<String, String> pageNamed = new HashMap<>() {
    {
      put("/", "메인에서 노는 중");
      put("/user/login", "로그인 중");
      put("/user/register", "회원가입 중");
      put("/planners", "플래너즈 메인");
      put("/planners/list", "플래너즈 둘러보는 중");
      put("/planners/member", "플래너즈 인간 세는 중");
      put("/planners/create", "플래너즈 만드는 중");
      put("/planners/admin", "플래너즈 관리 중");
      put("/planners/schedule", "일정 살피는 중");
      put("/planners/schedule/invite", "일정 생성 중");
      put("/planners/review", "리뷰 확인 중");
    }
  };

  @Autowired
  private PlannersService plannersService;

  @MessageMapping("/chat.status")
  @SendTo("/topic/status")
  public ResponseEntity<ChatStatusDTO> sendNotification(ChatStatusDTO message, ResponseUserDTO responseUserDTO) {
    Long myId = message.getChatterId() != null ? message.getChatterId() : 0L;
    String profileImg = ""; /* 기본 */
    // 기본적으로는 요청한 상태값을 그대로 따르지만
    String userLoc = message.getChatterLoc();
    // 페이지 주소가 있으면 그걸로 해석한다
    if (pageNamed.get(userLoc.split("\\?")[0]) != null) {
      userLoc = pageNamed.get(userLoc.split("\\?")[0]);
      message.setChatterLoc(userLoc);
    }
    if (myId != 0L) {
      profileImg = userRepository.findById(myId).get().getProfileImg();
      message.setProfileImg(profileImg); // 서버에서 채워 넣음
    }
    return ResponseEntity.ok(message);
  }

  @MessageMapping("/chat.send")
  @SendTo("/topic/chatroom")
  public Map<String, Object> sendChat(ChatDTO message, ResponseUserDTO responseUserDTO) {
    RestTemplate restTemplate = new RestTemplate();

    Map<String, Object> userMsg = new HashMap<>();
    Long myId = 0l; // 0은 클라이언트 아이디가 없는, 시스템 알림
    if (message.getSenderId() != null)
      myId = message.getSenderId();
    userMsg.put("uid", myId);

    int stationCode = 159; // 기본 부산
    String forWth = "오늘"; // 기본 오늘

    String[] args = message.getContent().split("\\s+");

    for (int i = 1; i < args.length; i++) {

      // 지역명인지 확인
      Integer stn = stationMap.get(args[i]);
      if (stn != null) {
        stationCode = stn;
        continue;
      }

      // 날짜인지 확인
      if (parseDate(args[i]) != null) {
        forWth = args[i];
      }
    }

    // 날씨의 아이
    if (message.getContent().equals("/날씨")
        || message.getContent().startsWith("/날씨 ")
        || message.getContent().startsWith("/wth ")) {

      String urlStr = "https://apihub.kma.go.kr/api/typ01/url/fct_afs_dl.php"
          + "?tmfc=0"
          + "&disp=0"
          + "&help=1"
          + "&authKey=인증키";

      try {

        String response = restTemplate.getForObject(urlStr, String.class);

        String dataLine = Arrays.stream(response.split("\n"))
            .filter(s -> !s.startsWith("#"))
            .filter(s -> !s.isBlank())
            .findFirst()
            .orElse(null);

        if (dataLine != null) {

          String[] cols = dataLine.trim().split("\\s+");

          int temp = Integer.parseInt(cols[12]);
          int rainProb = Integer.parseInt(cols[13]);

          String skyCode = cols[14];
          String prepCode = cols[15];

          String wf = dataLine.substring(
              dataLine.indexOf("\"") + 1,
              dataLine.lastIndexOf("\""));

          message.setContent(
              wf
                  + "<br>기온 : " + temp + "℃"
                  + "<br>강수확률 : " + rainProb + "%");
        }

      } catch (Exception e) {
        e.printStackTrace();
        message.setContent("날씨 정보를 찾을 수 없습니다.");
      }
    }
    userMsg.put("userMsg", message);
    if (myId != 0l)
      // System.out.println("유저 사진"+ userRepository.findById((long)
      // myId).get().getProfileImg());
      userMsg.put("userProfile", userRepository.findById((long) myId).get().getProfileImg());
    return userMsg;

  }

  @MessageMapping("/task.move")
  @SendTo("/topic/task")
  public TaskMoveDTO moveTask(TaskMoveDTO message) {
    return message;
  }

  @MessageMapping("/cursor.batch")
  @SendTo("/topic/cursor.batch")
  public List<CursorDTO> cursorBatch(@Payload CursorBatchDTO payload) {
    return payload.getCursors();
  }

  @MessageMapping("/task.drag.start")
  @SendTo("/topic/task.drag")
  public DragStateDTO dragStart(DragStateDTO message) {
    message.setType("START");
    return message;
  }

  @MessageMapping("/task.drag.move")
  @SendTo("/topic/task.drag.move")
  public DragMoveDTO dragMove(@Payload DragMoveDTO message) {
    return message;
  }

  @MessageMapping("/task.drag.end")
  @SendTo("/topic/task.drag")
  public DragStateDTO dragEnd(DragStateDTO message) {
    message.setType("END");
    return message;
  }
}
