import com.example.project.dto.ApplicationDTO;

public interface ApplicationService {
  void saveForm(Long tid, ApplicationDTO.FormSaveRequest request);

  void submitApplication(Long tid, ApplicationDTO.SubmitRequest request, Long uid) throws Exception;

  void approveApplication(Long applicationId);
  
}