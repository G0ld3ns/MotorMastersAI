package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.dto.DefectImpactResponse;
import com.motormasters.MotorMastersAI.model.DefectResult;
import com.motormasters.MotorMastersAI.service.DefectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/defects")
@RequiredArgsConstructor
public class DefectController {

    private final DefectService defectService;

    @PostMapping
    public ResponseEntity<String> addDefect(@RequestBody DefectResult defect) {
        defectService.addDefect(defect);
        return ResponseEntity.ok("Defektas pridėtas");
    }

    @GetMapping("/impact")
    public ResponseEntity<DefectImpactResponse> getImpact(
            @RequestParam String requestId) {
        return ResponseEntity.ok(defectService.getDefectImpact(requestId));
    }
}
