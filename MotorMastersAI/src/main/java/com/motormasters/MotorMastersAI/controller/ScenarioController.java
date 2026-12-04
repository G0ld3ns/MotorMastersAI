package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.RecommendationResponse;
import com.motormasters.MotorMastersAI.dto.ScenarioRequest;
import com.motormasters.MotorMastersAI.dto.ScenarioResponse;
import com.motormasters.MotorMastersAI.service.ScenarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/scenarios")
@RequiredArgsConstructor
public class ScenarioController {

    private final ScenarioService scenarioService;

    @PostMapping("/calculate")
    public ResponseEntity<ScenarioResponse> calculate(
            @RequestBody ScenarioRequest request) {
        return ResponseEntity.ok(scenarioService.calculate(request));
    }

    @GetMapping
    public ResponseEntity<List<ScenarioResponse>> getScenarios(
            @RequestParam("request_id") String requestId) {
        return ResponseEntity.ok(scenarioService.getScenarios(requestId));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScenario(@PathVariable Long id) {
        scenarioService.deleteScenario(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/search")
    public ResponseEntity<ScenarioResponse> getByCalculationId(
            @RequestParam("calculation_id") String calculationId) {
        // Čia turėtumėte išsikviesti servisą, kuris suranda įrašą pagal calculationId
        return ResponseEntity.ok(scenarioService.findByCalculationId(calculationId));
    }
    @GetMapping("/{requestId}/recommendation")
    public ResponseEntity<RecommendationResponse> getRecommendation(@PathVariable String requestId) {
        return ResponseEntity.ok(scenarioService.getAiRecommendation(requestId));
    }
}