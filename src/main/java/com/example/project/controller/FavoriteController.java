package com.example.project.controller;

import com.example.project.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Log4j2
@RequiredArgsConstructor
@RequestMapping("/favorite")
public class FavoriteController {
  private final FavoriteService favoriteService;

  @PostMapping("/")
  public ResponseEntity<Long> add(Long uid, @RequestParam Long tid) {
    Long result = favoriteService.add(uid, tid);
    if (result > 0L) {
      return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
    return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @GetMapping("/")
  public ResponseEntity<List<Long>> get(Long uid) {
    List<Long> result = favoriteService.get(uid);
    if (!result.isEmpty()) {
      return new ResponseEntity<>(result, HttpStatus.OK);
    }
    return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
  }

  @DeleteMapping("/")
  public ResponseEntity<Void> remove(Long uid, @RequestParam Long tid) {
    try {
      favoriteService.remove(uid, tid);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
