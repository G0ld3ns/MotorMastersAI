package com.motormasters.MotorMastersAI.history;

import com.motormasters.MotorMastersAI.history.dto.AnalysisHistoryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/history")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalysisHistoryController {

    private final AnalysisHistoryService service;

    public AnalysisHistoryController(AnalysisHistoryService service) {
        this.service = service;
    }

    // GET /history?userId=user-001
    // Returns all analyses for a user
    @GetMapping
    public ResponseEntity<List<AnalysisHistoryResponse>> getHistory(
            @RequestParam String userId) {
        return ResponseEntity.ok(service.getHistoryByUser(userId));
    }

    // GET /history/{id}
    // Returns single analysis details
    @GetMapping("/{id}")
    public ResponseEntity<AnalysisHistoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // POST /history/seed
    // Creates hardcoded demo entry for testing
    @PostMapping("/seed")
    public ResponseEntity<AnalysisHistory> seed() {
        return ResponseEntity.ok(service.saveHardcoded());
    }
}