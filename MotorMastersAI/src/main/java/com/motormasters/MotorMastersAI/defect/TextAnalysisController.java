package com.motormasters.MotorMastersAI.defect;

import com.motormasters.MotorMastersAI.defect.dto.TextDefectRequest;
import com.motormasters.MotorMastersAI.defect.dto.TextDefectResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/text")
@CrossOrigin(origins = "http://localhost:5173") // Vite dev server
public class TextAnalysisController {

    private final TextDefectService defectService;

    public TextAnalysisController(TextDefectService defectService) {
        this.defectService = defectService;
    }

    /**
     * POST /text/defects
     * Body: { "text": "Automobilis su rūdimis ir įbrėžimais" }
     */
    @PostMapping("/defects")
    public ResponseEntity<TextDefectResponse> analyzeText(
            @com.motormasters.MotorMastersAI.defect.Valid @RequestBody TextDefectRequest request) {

        TextDefectResponse response = defectService.analyzeText(request);
        return ResponseEntity.ok(response);
    }
}