@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
  private final PlannersApplicationRepository applicationRepository;
// (Repository 등 의존성 주입)
    @Override

    public void submitApplication(Long tid, ApplicationDTO.SubmitRequest request, Long uid) throws Exception {
        // 컨트롤러에 있던 데이터 변환, 엔티티 생성, DB 저장 등의 로직을 그대로 가져옵니다.
        // + 알림 전송 로직 등 추가
    }
    
    // ... 다른 구현 메서드들
}
