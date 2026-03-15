package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.service.AnalysisService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analysis")
public class AnalysisController {

  private final AnalysisService service;

  public AnalysisController(AnalysisService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<?> createAnalysis(
      @Valid @RequestBody AnalysisRequestDTO dto
  ) {

    String requestId = service.createAnalysisRequest(dto);

    return ResponseEntity.ok(
        Map.of("request_id", requestId)
    );
  }
}