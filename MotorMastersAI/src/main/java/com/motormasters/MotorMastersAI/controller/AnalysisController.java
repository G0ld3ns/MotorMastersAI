package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.AnalysisRequestDTO;
import com.motormasters.MotorMastersAI.dto.AnalysisScenarioDTO;
import com.motormasters.MotorMastersAI.service.AnalysisService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

  @GetMapping
  public ResponseEntity<List<AnalysisScenarioDTO>> getAllScenarios() {
    List<AnalysisScenarioDTO> scenarios = service.getAllScenarios();
    return ResponseEntity.ok(scenarios);
  }

  @GetMapping("/{id}")
  public ResponseEntity<AnalysisScenarioDTO> getAnalysisScenario(
      @PathVariable("id") String id
  ) {
    AnalysisScenarioDTO scenario = service.getAnalysisScenario(id);
    return ResponseEntity.ok(scenario);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteAnalysisScenario(
      @PathVariable("id") String id
  ) {
    service.deleteAnalysisScenario(id);
    return ResponseEntity.noContent().build();
  }
}