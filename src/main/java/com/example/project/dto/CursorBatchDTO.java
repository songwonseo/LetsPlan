package com.example.project.dto;

import java.util.List;

public class CursorBatchDTO {
  private List<CursorDTO> cursors;

  public CursorBatchDTO() {
  }

  public List<CursorDTO> getCursors() {
    return cursors;
  }

  public void setCursors(List<CursorDTO> cursors) {
    this.cursors = cursors;
  }
}