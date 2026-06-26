package com.example.project.common;

public class ApplicationFormDefaults {
  public static final String DEFAULT_FORM_SCHEMA_JSON =
  "[{\"question\":\"아직 가입양식 없는데 진짜 들어오려고? 잘생각해봐. 여긴 관리도 안되는 그런곳인데.\"}]";

  public static boolean isEmptySchema(String formSchema){
    return formSchema == null || formSchema.isBlank() || "[]".equals(formSchema.trim());
  }
}